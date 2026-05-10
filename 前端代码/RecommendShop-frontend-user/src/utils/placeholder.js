const svgTemplate = ({ label, bgColor, textColor }) => `
<svg xmlns="http://www.w3.org/2000/svg" width="640" height="640" viewBox="0 0 640 640">
  <defs>
    <linearGradient id="grad" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="${bgColor}" stop-opacity="0.85" />
      <stop offset="100%" stop-color="#ffffff" stop-opacity="0.35" />
    </linearGradient>
  </defs>
  <rect width="640" height="640" rx="48" fill="url(#grad)" />
  <circle cx="480" cy="160" r="70" fill="rgba(255,255,255,0.35)" />
  <circle cx="150" cy="470" r="90" fill="rgba(255,255,255,0.3)" />
  <text x="50%" y="54%" text-anchor="middle" font-size="36" font-family="PingFang SC, Microsoft YaHei, sans-serif" fill="${textColor}">
    ${label}
  </text>
</svg>
`

export const createPlaceholder = (label, bgColor = "#c7d2fe", textColor = "#1e3a8a") => {
  const svg = svgTemplate({ label, bgColor, textColor })
  return `data:image/svg+xml;utf8,${encodeURIComponent(svg)}`
}
