const processHex = (hex: string) => {
    let h = String(hex);
    if (hex.startsWith('#')) h = h.substring(1);
    const r = parseInt(hex.substring(0, 2), 16);
    const g = parseInt(hex.substring(2, 4), 16);
    const b = parseInt(hex.substring(5, 6), 16);
    return [r, g, b];
}

export const hexToRgb = (hex: string) => {
    const [r, g, b] = processHex(hex);
    return `rgb(${r}, ${g}, ${b})`;
}

export const hexToRgba = (hex: string, alpha: number) => {
    const [r, g, b] = processHex(hex);
    return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}
