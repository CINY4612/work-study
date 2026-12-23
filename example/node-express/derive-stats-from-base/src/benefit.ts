export type Stats = Readonly<{ points: number; shippingFee: number }>;
export type Tier = Readonly<{ pointBonus: number; shippingDiscount: number }>; // 단위: %

// 항상 base에서 계산한다. 이전 등급의 효과는 남지 않는다
export function statsFor(base: Stats, tier: Tier): Stats {
  return {
    points: Math.round((base.points * (100 + tier.pointBonus)) / 100),
    shippingFee: Math.round((base.shippingFee * (100 - tier.shippingDiscount)) / 100),
  };
}
