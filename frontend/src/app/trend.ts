export function linearTrend(values: number[]): number[] {
  if (values.length === 0) return [];
  const n = values.length;
  const sumX = (n * (n - 1)) / 2;
  const sumY = values.reduce((sum, value) => sum + value, 0);
  const sumXX = values.reduce((sum, _value, index) => sum + index * index, 0);
  const sumXY = values.reduce((sum, value, index) => sum + index * value, 0);
  const denominator = n * sumXX - sumX * sumX;
  if (denominator === 0) return values.map(() => values[0]);

  const slope = (n * sumXY - sumX * sumY) / denominator;
  const intercept = (sumY - slope * sumX) / n;
  return values.map((_value, index) => intercept + slope * index);
}
