const medalColors = ['#ffd700', '#c0c0c0', '#cd7f32']

export function medalStyle(index: number): Record<string, string> {
  if (index < 3) {
    return { background: `linear-gradient(135deg, ${medalColors[index]}, ${medalColors[index]}cc)` }
  }
  return { background: '#f0f0f0', color: '#999' }
}
