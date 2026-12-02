import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { ticketApi } from './ticketApi'

describe('ticketApi', () => {
  beforeEach(() => vi.stubGlobal('localStorage', { getItem: () => 'test-token' }))
  afterEach(() => vi.unstubAllGlobals())

  it('creates tickets using the ticket API payload', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response(JSON.stringify({ id: '1', title: 'Printer', status: 'OPEN' }), { status: 200 }))
    vi.stubGlobal('fetch', fetchMock)

    await expect(ticketApi.create({ title: 'Printer', description: '', status: 'OPEN' })).resolves.toMatchObject({ id: '1' })
    expect(fetchMock).toHaveBeenCalledWith('/api/tickets', expect.objectContaining({ method: 'POST' }))
  })

  it('returns no data for a successful delete', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(null, { status: 204 })))
    await expect(ticketApi.remove('ticket-id')).resolves.toBeNull()
  })
})
