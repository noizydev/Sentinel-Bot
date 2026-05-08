import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Navbar } from '../components/layout/Navbar'
import { Card, CardHeader, CardTitle } from '../components/ui/Card'
import { Button } from '../components/ui/Button'
import { serverService } from '../services/serverService'

export function SettingsPage() {
  const { serverId } = useParams<{ serverId: string }>()
  const navigate = useNavigate()

  const [badword, setBadword] = useState('')
  const [badwords, setBadwords] = useState<string[]>([])
  const [whitelistUser, setWhitelistUser] = useState('')
  const [whitelistUsers, setWhitelistUsers] = useState<string[]>([])
  const [saving, setSaving] = useState(false)
  const [saved, setSaved] = useState(false)

  useEffect(() => {
    serverService.getBadwords(serverId!)
      .then((data: any) => {
        try {
          const words = JSON.parse(data?.badwords ?? '[]')
          if (Array.isArray(words)) setBadwords(words)
        } catch (_) {}
      })
      .catch(() => {})

    serverService.getWhitelist(serverId!)
      .then((data: any) => {
        try {
          const users = JSON.parse(data?.whitelistUsers ?? '[]')
          if (Array.isArray(users)) setWhitelistUsers(users)
        } catch (_) {}
      })
      .catch(() => {})
  }, [serverId])

  const addBadword = () => {
    const w = badword.trim().toLowerCase()
    if (w && !badwords.includes(w)) {
      setBadwords(prev => [...prev, w])
      setBadword('')
    }
  }

  const addWhitelistUser = () => {
    const u = whitelistUser.trim()
    if (u && !whitelistUsers.includes(u)) {
      setWhitelistUsers(prev => [...prev, u])
      setWhitelistUser('')
    }
  }

  const saveAll = async () => {
    setSaving(true)
    try {
      await serverService.updateBadwords(serverId!, badwords)
      await serverService.updateWhitelist(serverId!, [], whitelistUsers)
      setSaved(true)
      setTimeout(() => setSaved(false), 2000)
    } catch (_) { /* handle silently */ } finally {
      setSaving(false)
    }
  }

  return (
    <div className="min-h-screen bg-[#07090F] grid-bg">
      <Navbar />

      <div className="max-w-3xl mx-auto px-6 py-10">
        {/* Header */}
        <div className="mb-8 animate-fade-up">
          <button
            onClick={() => navigate(`/dashboard/${serverId}`)}
            className="font-mono text-xs text-slate-600 hover:text-sky-400 transition-colors uppercase tracking-wider mb-2 flex items-center gap-1"
          >
            ← Back
          </button>
          <h1 className="font-display font-bold text-2xl text-white">Filter Settings</h1>
          <p className="font-mono text-xs text-slate-600 mt-1">{serverId}</p>
        </div>

        <div className="flex flex-col gap-4">
          {/* Badwords */}
          <Card className="animate-fade-up-delay-1">
            <CardHeader>
              <CardTitle>Badwords Filter</CardTitle>
              <span className="s-tag s-tag-danger">{badwords.length} words</span>
            </CardHeader>
            <p className="text-xs text-slate-600 mb-4">
              Messages containing these words trigger a Minor violation (timeout).
            </p>
            <div className="flex gap-2 mb-4">
              <input
                className="s-input"
                value={badword}
                onChange={e => setBadword(e.target.value)}
                onKeyDown={e => e.key === 'Enter' && addBadword()}
                placeholder="Type a word and press Enter..."
              />
              <Button variant="outline" size="sm" onClick={addBadword}>Add</Button>
            </div>
            {badwords.length > 0 ? (
              <div className="flex flex-wrap gap-1.5">
                {badwords.map(w => (
                  <button
                    key={w}
                    onClick={() => setBadwords(prev => prev.filter(x => x !== w))}
                    className="s-tag s-tag-danger cursor-pointer hover:bg-red-500/25 transition-colors"
                  >
                    {w}
                    <span className="ml-1 opacity-60">×</span>
                  </button>
                ))}
              </div>
            ) : (
              <p className="font-mono text-xs text-slate-700">No banned words added yet.</p>
            )}
          </Card>

          {/* Whitelist */}
          <Card className="animate-fade-up-delay-2">
            <CardHeader>
              <CardTitle>Whitelisted Users</CardTitle>
              <span className="s-tag s-tag-success">{whitelistUsers.length} users</span>
            </CardHeader>
            <p className="text-xs text-slate-600 mb-4">
              Discord user IDs exempt from all filters. Add moderators and trusted members here.
            </p>
            <div className="flex gap-2 mb-4">
              <input
                className="s-input font-mono text-sm"
                value={whitelistUser}
                onChange={e => setWhitelistUser(e.target.value)}
                onKeyDown={e => e.key === 'Enter' && addWhitelistUser()}
                placeholder="Discord User ID (e.g. 123456789012345678)"
              />
              <Button variant="outline" size="sm" onClick={addWhitelistUser}>Add</Button>
            </div>
            {whitelistUsers.length > 0 ? (
              <div className="flex flex-col gap-1.5">
                {whitelistUsers.map(u => (
                  <div key={u} className="flex items-center justify-between py-1.5 px-3 rounded-lg bg-white/3 border border-white/5">
                    <span className="font-mono text-xs text-slate-400">{u}</span>
                    <button
                      onClick={() => setWhitelistUsers(prev => prev.filter(x => x !== u))}
                      className="text-slate-600 hover:text-red-400 transition-colors text-xs ml-4"
                    >
                      Remove
                    </button>
                  </div>
                ))}
              </div>
            ) : (
              <p className="font-mono text-xs text-slate-700">No whitelisted users yet.</p>
            )}
          </Card>

          {/* Punishment reference */}
          <Card className="animate-fade-up-delay-3">
            <CardHeader>
              <CardTitle>Punishment Matrix</CardTitle>
              <span className="font-mono text-xs text-slate-600">Read-only</span>
            </CardHeader>
            <div className="grid grid-cols-3 gap-3">
              {[
                { type: 'MINOR', action: 'Timeout (10 min)', color: 's-tag-info' },
                { type: 'MEDIUM', action: 'Kick', color: 's-tag-warning' },
                { type: 'MAJOR', action: 'Permanent Ban', color: 's-tag-danger' },
              ].map(row => (
                <div key={row.type} className="text-center p-3 rounded-lg bg-white/3 border border-white/5">
                  <span className={`s-tag ${row.color} mb-2 inline-block`}>{row.type}</span>
                  <p className="text-xs text-slate-500 mt-1">{row.action}</p>
                </div>
              ))}
            </div>
          </Card>

          {/* Save */}
          <div className="flex justify-end animate-fade-up-delay-4">
            <Button onClick={saveAll} loading={saving} className="min-w-32">
              {saved ? '✓ Saved' : 'Save Settings'}
            </Button>
          </div>
        </div>
      </div>
    </div>
  )
}
