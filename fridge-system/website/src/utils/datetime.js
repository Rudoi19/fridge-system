export function ldtToInput(dt) {
    if (!dt) return ''
    return dt.slice(0, 16)
}
export function inputToLdt(v) {
    if (!v) return null
    return v.length === 16 ? v + ':00' : v
}
export function prettyLdt(dt) {
    return dt ? dt.replace('T',' ') : '—'
}
export function prettyDate(d) {
    return d || '—'
}
export function badgeForExpiry(isoDate) {
    if (!isoDate) return { cls: 'badge bg-secondary', text: 'без дати' }
    const today = new Date()
    const d = new Date(isoDate + 'T00:00:00')
    const diffDays = Math.floor((d - new Date(today.toDateString())) / (1000*60*60*24))
    if (diffDays < 0) return { cls: 'badge bg-danger', text: isoDate + ' (простр.)' }
    if (diffDays <= 2) return { cls: 'badge bg-warning text-dark', text: isoDate + ` (за ${diffDays} дн.)` }
    return { cls: 'badge bg-success', text: isoDate }
}