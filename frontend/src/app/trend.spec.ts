import { linearTrend } from './trend';

describe('linearTrend', () => {
  it('calculates a linear trend', () => {
    expect(linearTrend([1, 2, 3])).toEqual([1, 2, 3]);
  });

  it('returns an empty list for no values', () => {
    expect(linearTrend([])).toEqual([]);
  });

  it('calculates a regression for non-linear values', () => {
    const trend = linearTrend([1, 3, 2]);
    expect(trend[0]).toBeCloseTo(1.5);
    expect(trend[1]).toBeCloseTo(2);
    expect(trend[2]).toBeCloseTo(2.5);
  });
});
