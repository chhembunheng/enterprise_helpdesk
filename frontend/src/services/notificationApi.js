export async function listNotifications() {
  const response = await fetch('/notification-api/notifications', {
    signal: AbortSignal.timeout(10000),
    headers: { Authorization: 'Bearer ' + localStorage.getItem('helpdesk_access_token') },
  })
  if (!response.ok) throw new Error('Notifications are unavailable. Retrying automatically.')
  return response.json()
}
