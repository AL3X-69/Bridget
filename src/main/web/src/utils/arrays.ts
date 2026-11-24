export const range = (a: number, b?: number) => {
    const start = b === undefined ? 0 : a;
    const end = b === undefined ? a : b;
    return Array.from({ length: end - start }, (_, i) => start + i);
};

export const max = (arr: number[]) => {
    return arr.reduce((a, b) => Math.max(a, b), -Infinity);
};

export const getFirstNonNull = (...sortResults: number[]) => {
    for (let sortResult of sortResults) {
        if (sortResult != 0) return sortResult;
    }
    return 0;
};
