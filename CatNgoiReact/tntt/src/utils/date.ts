// Local calendar date as "YYYY-MM-DD". Unlike `d.toISOString().split('T')[0]` (UTC),
// this matches what's actually on the user's clock — important for Vietnam (UTC+7):
// toISOString() rolls the date back by one between 00:00 and 06:59 local time, e.g.
// exactly when a GLV opens the app ahead of a ~7:30 Sunday session.
export const toLocalDateString = (d: Date): string => {
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
};
