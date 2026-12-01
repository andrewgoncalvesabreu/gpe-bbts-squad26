import { NavLink } from 'react-router-dom'

interface NavItem {
  label: string
  icon: string
  to: string
  enabled: boolean
}

// Mesma ordem do protótipo. Habilite (enabled: true) conforme cada módulo for implementado.
const NAV_ITEMS: NavItem[] = [
  { label: 'Dash', icon: 'pi-chart-bar', to: '/dashboard', enabled: true },
  { label: 'Prosp', icon: 'pi-file', to: '/prospeccao', enabled: false },
  { label: 'Oportunidades', icon: 'pi-lightbulb', to: '/oportunidades', enabled: true },
  { label: 'Projetos', icon: 'pi-briefcase', to: '/projetos', enabled: true },
  { label: 'Parceiros', icon: 'pi-users', to: '/parceiros', enabled: true },
  { label: 'Due Dil', icon: 'pi-shield', to: '/due-diligence', enabled: false },
  { label: 'Instrumentos', icon: 'pi-folder', to: '/instrumentos', enabled: true },
  { label: 'Docs', icon: 'pi-file-edit', to: '/documentos', enabled: true },
  { label: 'Auditoria', icon: 'pi-history', to: '/auditorias', enabled: true },
  { label: 'Exec', icon: 'pi-chart-line', to: '/atividades', enabled: true },
  { label: 'Financ', icon: 'pi-wallet', to: '/gestao-parcerias', enabled: true },
  { label: 'Gov', icon: 'pi-heart', to: '/comites', enabled: true },
  { label: 'Evid', icon: 'pi-paperclip', to: '/evidencias', enabled: true },
  { label: 'Result', icon: 'pi-print', to: '/indicadores', enabled: true },
  { label: 'Med', icon: 'pi-chart-line', to: '/medicoes', enabled: true },
  { label: 'Metas', icon: 'pi-flag', to: '/metas', enabled: true },
  { label: 'Encerra', icon: 'pi-sliders-h', to: '/encerramento', enabled: false },
  { label: 'Admin', icon: 'pi-cog', to: '/admin', enabled: false },
]

export function Sidebar() {
  return (
    <aside className="sticky top-0 flex h-screen w-24 shrink-0 flex-col items-center gap-1 overflow-y-auto border-r border-zinc-200 bg-white py-3">
      <div className="mb-3 flex h-10 w-10 items-center justify-center rounded-full bg-zinc-700 text-xs font-bold text-white">
        S-P
      </div>

      {NAV_ITEMS.map((item) =>
        item.enabled ? (
          <NavLink
            key={item.to}
            to={item.to}
            className={({ isActive }) =>
            `flex w-20 flex-col items-center gap-0.5 rounded-lg px-1 py-2 text-[10px] font-medium no-underline outline-none focus-visible:ring-2 focus-visible:ring-zinc-400 focus-visible:ring-offset-2 ${
                isActive ? 'bg-zinc-100 text-zinc-900' : 'text-zinc-500 hover:bg-zinc-50'
              }`
            }
            title={item.label}
            aria-label={item.label}
          >
            <i className={`pi ${item.icon} text-lg`} />
            <span className="max-w-full break-words text-center leading-tight">{item.label}</span>
          </NavLink>
        ) : (
          <div
            key={item.to}
            title="Módulo ainda não implementado"
            className="flex w-20 cursor-not-allowed flex-col items-center gap-0.5 px-1 py-2 text-[10px] text-zinc-300"
          >
            <i className={`pi ${item.icon} text-lg`} />
            <span className="max-w-full break-words text-center leading-tight">{item.label}</span>
          </div>
        ),
      )}
    </aside>
  )
}
