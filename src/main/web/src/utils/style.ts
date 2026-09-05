const processHex = (hex: string): [number, number, number] => {
    if (hex.startsWith('#')) hex = hex.substring(1);
    const r = parseInt(hex.substring(0, 2), 16);
    const g = parseInt(hex.substring(2, 4), 16);
    const b = parseInt(hex.substring(4, 6), 16);
    return [r, g, b];
};

const toHex = (r: number, g: number, b: number): string => {
    return `#${[r, g, b]
        .map(v => v.toString(16).padStart(2, "0"))
        .join("")}`;
};

export const hexToRgb = (hex: string) => {
    const [r, g, b] = processHex(hex);
    return `rgb(${r}, ${g}, ${b})`;
};

export const hexToRgba = (hex: string, alpha: number) => {
    const [r, g, b] = processHex(hex);
    return `rgba(${r}, ${g}, ${b}, ${alpha})`;
};

export const interpolateGradient = (start: string, end: string, a: number) => {
    a = Math.min(Math.max(a, 0), 1);
    const [r1, g1, b1] = processHex(start);
    const [r2, g2, b2] = processHex(end);
    return toHex(
        Math.round(r1 + (r2 - r1) * a),
        Math.round(g1 + (g2 - g1) * a),
        Math.round(b1 + (b2 - b1) * a)
    );
};

export const getTextColor = (bg: string) => {
    const [r, g, b] = processHex(bg);
    const brightness = r * 0.299 + g * 0.587 + b * 0.114;
    return brightness > 150 ? "#000000" : "#ffffff";
};
