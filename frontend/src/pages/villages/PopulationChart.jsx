
import { useState } from 'react'

function PopulationChart({ records }) {
  const [selectedSource, setSelectedSource] = useState('')

  const groups = new Map()

  records.forEach((record) => {
    const source = record.source
    const key = String(source?.id ?? source?.title ?? 'unknown')

    if (!groups.has(key)) {
      groups.set(key, {
        title: source?.title || 'Unknown source',
        records: [],
      })
    }

    groups.get(key).records.push(record)
  })

  const sourceKey = groups.has(selectedSource)
    ? selectedSource
    : groups.keys().next().value

  const group = groups.get(sourceKey)

  const data = [...(group?.records || [])].sort(
    (a, b) => a.referenceYear - b.referenceYear
  )

  if (data.length < 2 && groups.size < 2) return null

  const first = data[0]
  const latest = data[data.length - 1]

  const values = data.map((record) => record.population)
  const min = Math.min(...values)
  const max = Math.max(...values)

  const range = max - min || Math.max(max * 0.1, 1)
  const roughStep = range / 4

  const magnitude = Math.pow(
    10,
    Math.floor(Math.log10(roughStep))
  )

  const step =
    Math.ceil(roughStep / magnitude) * magnitude

  const lower = Math.max(0, Math.floor(min / step) * step)

  const upper = Math.max(
    lower + step,
    Math.ceil(max / step) * step
  )

  const width = 760
  const height = 280

  const left = 68
  const right = 25
  const top = 25
  const bottom = 45

  const chartWidth = width - left - right
  const chartHeight = height - top - bottom

  function getX(year) {
    const yearRange =
      latest.referenceYear - first.referenceYear || 1

    return left +
      ((year - first.referenceYear) / yearRange) * chartWidth
  }

  function getY(population) {
    return top +
      ((upper - population) / (upper - lower)) * chartHeight
  }

  const points = data.map((record) => ({
    x: getX(record.referenceYear),
    y: getY(record.population),
    year: record.referenceYear,
    population: record.population,
  }))

  const line = points
    .map((point) => `${point.x},${point.y}`)
    .join(' ')

  const area = [
    `${points[0].x},${height - bottom}`,
    line,
    `${points[points.length - 1].x},${height - bottom}`,
  ].join(' ')

  const ticks = Array.from(
    { length: Math.round((upper - lower) / step) + 1 },
    (_, index) => lower + index * step
  )

  const isProjection = /project/i.test(group.title)

  const uniqueYears =
    new Set(data.map((record) => record.referenceYear)).size

  return (
    <div className="population-chart">

      {groups.size > 1 && (
        <div className="population-source-filter">
          <label htmlFor="population-source">
            Population Source
          </label>

          <select
            id="population-source"
            value={sourceKey}
            onChange={(e) => setSelectedSource(e.target.value)}
          >
            {[...groups.entries()].map(([key, source]) => (
              <option key={key} value={key}>
                {source.title}
              </option>
            ))}
          </select>
        </div>
      )}

      <div className="population-summary">

        <div className="population-summary-item">
          <span>Earliest Record · {first.referenceYear}</span>
          <strong>
            {first.population.toLocaleString('en-US')}
          </strong>
        </div>

        <div className="population-summary-item">
          <span>Latest Record · {latest.referenceYear}</span>
          <strong>
            {latest.population.toLocaleString('en-US')}
          </strong>
        </div>

      </div>

      <h4>Population Growth</h4>

      {data.length < 2 || uniqueYears !== data.length ? (
        <p>More comparable records are needed for a trend chart.</p>
      ) : (
        <div className="population-chart-scroll">

          <svg
            viewBox={`0 0 ${width} ${height}`}
            className="population-chart-svg"
            role="img"
            aria-label="Population trend by year"
          >

            {ticks.map((value) => (
              <g key={value}>

                <line
                  x1={left}
                  x2={width - right}
                  y1={getY(value)}
                  y2={getY(value)}
                  stroke="#dce5d8"
                  strokeDasharray="5 5"
                />

                <text
                  x={left - 12}
                  y={getY(value) + 4}
                  textAnchor="end"
                  fill="#617266"
                  fontSize="12"
                >
                  {Math.round(value).toLocaleString('en-US')}
                </text>

              </g>
            ))}

            <polygon
              points={area}
              fill="#dfe9d8"
              opacity="0.65"
            />

            <polyline
              points={line}
              fill="none"
              stroke="#426b4a"
              strokeWidth="3"
              strokeLinejoin="round"
              strokeLinecap="round"
            />

            {points.map((point, index) => (
              <g key={point.year}>

                <circle
                  cx={point.x}
                  cy={point.y}
                  r="5"
                  fill="#426b4a"
                  stroke="#ffffff"
                  strokeWidth="2"
                >
                  <title>
                    {`${point.year}: ${point.population.toLocaleString('en-US')}`}
                  </title>
                </circle>

                {(index % Math.ceil(data.length / 10) === 0 ||
                  index === data.length - 1) && (
                  <text
                    x={point.x}
                    y={height - 15}
                    textAnchor="middle"
                    fill="#617266"
                    fontSize="12"
                  >
                    {point.year}
                  </text>
                )}

              </g>
            ))}

          </svg>

        </div>
      )}

      <p className="population-chart-note">
        Source: {group.title}
      </p>

      {isProjection && (
        <p className="population-chart-note">
          These figures are population projections,
          not actual census counts.
        </p>
      )}

    </div>
  )
}

export default PopulationChart
