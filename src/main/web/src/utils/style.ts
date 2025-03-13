const processHex = (hex: string): [number, number, number] => {
    let h = String(hex);
    if (hex.startsWith('#')) h = h.substring(1);
    const r = parseInt(h.substring(0, 2), 16);
    const g = parseInt(h.substring(2, 4), 16);
    const b = parseInt(h.substring(4, 6), 16);
    return [r, g, b];
};

export const hexToRgb = (hex: string) => {
    const [r, g, b] = processHex(hex);
    return `rgb(${r}, ${g}, ${b})`;
};

export const hexToRgba = (hex: string, alpha: number) => {
    const [r, g, b] = processHex(hex);
    return `rgba(${r}, ${g}, ${b}, ${alpha})`;
};

//export const rgb2tsv

export const getTextColor = (bg: string) => {
    const [r, g, b] = processHex(bg);
    const brightness = r * 0.299 + g * 0.587 + b * 0.114;
    return brightness > 150 ? "#000000" : "#ffffff";
};
