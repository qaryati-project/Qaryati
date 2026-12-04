import http from 'k6/http';
import { check } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export const options = {
  stages: [
    { duration: '5s', target: 10 },
    { duration: '40s', target: 10 },
    { duration: '5s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<800'],
  },
};

const TERMS = ['Beit', 'Deir', 'Kafr', 'Tal', 'Ain', 'Khirbet', 'Wadi', 'Jabal', 'Zeitun', 'Hajar'];
const GOVS = ['Nablus', 'Ramallah', 'Hebron', 'Jenin', 'Tulkarm', 'Qalqilya',
              'Salfit', 'Tubas', 'Jericho', 'Bethlehem', 'Jerusalem'];
const pick = (arr) => arr[Math.floor(Math.random() * arr.length)];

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
  const headers = { Authorization: `Bearer ${data.token}` };
  const roll = Math.random();
  let res;

  if (roll < 0.6) {
    // search by name (most common read)
    const page = Math.floor(Math.random() * 20);
    res = http.get(
      `${BASE_URL}/api/v1/villages?name=${pick(TERMS)}&page=${page}&size=20`,
      { headers, tags: { name: 'GET /villages?name' } });
  } else if (roll < 0.8) {
    // filter by governorate
    res = http.get(
      `${BASE_URL}/api/v1/villages?governorate=${pick(GOVS)}&page=0&size=20`,
      { headers, tags: { name: 'GET /villages?governorate' } });
  } else {
    // village details (APPROVED villages are ids 5001..30000)
    const id = 5001 + Math.floor(Math.random() * 25000);
    res = http.get(
      `${BASE_URL}/api/v1/villages/${id}`,
      { headers, tags: { name: 'GET /villages/{id}' } });
  }

  check(res, { 'status is 200': (r) => r.status === 200 });
}