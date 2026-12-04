import http from 'k6/http';
import { check } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
// Use RUN=0 for the "before" run and RUN=1 for "after": each run writes
// different (village, source, year) combinations, so there are no 409 conflicts.
const OFFSET = Number(__ENV.RUN || 0) * 1000000;

export const options = {
  stages: [
    { duration: '5s', target: 10 },
    { duration: '40s', target: 10 },
    { duration: '5s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<1000'],
  },
};

export function setup() {
  const res = http.post(
    `${BASE_URL}/api/v1/auth/login`,
    JSON.stringify({ username: __ENV.K6_USER, password: __ENV.K6_PASS }),
    { headers: { 'Content-Type': 'application/json' } });
  if (res.status !== 200) {
    throw new Error(`Login failed: ${res.status} ${res.body}`);
  }
  return { token: res.body.trim() };
}

export default function (data) {
  // unique number per VU / iteration / run
  const uid = OFFSET + (__VU - 1) * 100000 + __ITER;
  const villageId = 1 + (uid % 5000);                 // DRAFT villages: ids 1..5000
  const rest = Math.floor(uid / 5000);
  const sourceId = 1 + (rest % 20);                   // 20 seeded sources
  const year = 1500 + (Math.floor(rest / 20) % 520);  // 1500..2019

  const body = JSON.stringify({
    population: 500 + (uid % 20000),
    referenceYear: year,
    sourceId: sourceId,
    notes: 'k6 write test',
  });

  const res = http.post(
    `${BASE_URL}/api/v1/villages/${villageId}/population`,
    body,
    {
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${data.token}`,
      },
      tags: { name: 'POST /villages/{id}/population' },
    });

  check(res, { 'created (201)': (r) => r.status === 201 });
}