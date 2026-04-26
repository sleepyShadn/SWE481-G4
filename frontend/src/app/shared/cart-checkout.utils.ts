export interface CartLineDisplay {
  movieId: string;
  quantity: number;
  title: string;
}

export function normalizeCardDigits(raw: string): string {
  return raw.replace(/\D/g, '');
}

function luhnValid(digits: string): boolean {
  let sum = 0;
  let alternate = false;
  for (let i = digits.length - 1; i >= 0; i--) {
    let digit = parseInt(digits.charAt(i), 10);
    if (Number.isNaN(digit)) {
      return false;
    }
    if (alternate) {
      digit *= 2;
      if (digit > 9) {
        digit -= 9;
      }
    }
    sum += digit;
    alternate = !alternate;
  }
  return sum % 10 === 0;
}

export function isValidCardNumber(digits: string): boolean {
  return digits.length >= 13 && digits.length <= 19 && luhnValid(digits);
}

/** `expirationDate` from `<input type="date">` (YYYY-MM-DD). */
export function isExpirationDateNotPast(yyyyMmDd: string): boolean {
  const m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(yyyyMmDd.trim());
  if (!m) {
    return false;
  }
  const y = Number(m[1]);
  const mo = Number(m[2]);
  const d = Number(m[3]);
  const exp = new Date(y, mo - 1, d);
  exp.setHours(0, 0, 0, 0);
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return exp.getTime() >= today.getTime();
}

export function cartItemsToDisplayLines(
  items: { movieId: string; quantity: number; title?: string }[],
): CartLineDisplay[] {
  return items.map((i) => ({
    movieId: i.movieId,
    quantity: i.quantity,
    title: (i.title && i.title.trim()) || i.movieId,
  }));
}
