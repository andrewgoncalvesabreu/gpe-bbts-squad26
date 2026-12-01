import { Navigate, Route, Routes } from 'react-router-dom'
import { AppLayout } from '../components/layout/AppLayout'
import NotFoundPage from '../pages/NotFoundPage'
import OportunidadeDetailPage from '../pages/oportunidades/OportunidadeDetailPage'
import OportunidadeFormPage from '../pages/oportunidades/OportunidadeFormPage'
import OportunidadesListPage from '../pages/oportunidades/OportunidadesListPage'
import ParceiroDetailPage from '../pages/parceiros/ParceiroDetailPage'
import ParceiroFormPage from '../pages/parceiros/ParceiroFormPage'
import ParceirosListPage from '../pages/parceiros/ParceirosListPage'
import InstrumentosPage from '../pages/instrumentos/InstrumentosPage'
import DocumentosPage from '../pages/documentos/DocumentosPage'
import ProjetosPage from '../pages/projetos/ProjetosPage'
import AuditoriaPage from '../pages/auditoria/AuditoriaPage'
import DashboardPage from '../pages/dashboard/DashboardPage'
import ComitesPage from '../pages/comites/ComitesPage'
import GestaoParceriasPage from '../pages/gestao-parcerias/GestaoParceriasPage'
import AtividadesProjetoPage from '../pages/atividades/AtividadesProjetoPage'
import EvidenciasEntregaPage from '../pages/evidencias/EvidenciasEntregaPage'
import IndicadoresPage from '../pages/indicadores/IndicadoresPage'
import MedicoesIndicadorPage from '../pages/medicoes/MedicoesIndicadorPage'
import MetasIndicadorPage from '../pages/metas/MetasIndicadorPage'

export function AppRoutes() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route index element={<Navigate to="/parceiros" replace />} />
        <Route path="dashboard" element={<DashboardPage />} />
        <Route path="comites" element={<ComitesPage />} />
        <Route path="gestao-parcerias" element={<GestaoParceriasPage />} />
        <Route path="atividades" element={<AtividadesProjetoPage />} />
        <Route path="evidencias" element={<EvidenciasEntregaPage />} />
        <Route path="indicadores" element={<IndicadoresPage />} />
        <Route path="medicoes" element={<MedicoesIndicadorPage />} />
        <Route path="metas" element={<MetasIndicadorPage />} />

        {/* Módulo Parceiros */}
        <Route path="parceiros" element={<ParceirosListPage />} />
        <Route path="parceiros/novo" element={<ParceiroFormPage />} />
        <Route path="parceiros/:id" element={<ParceiroDetailPage />} />
        <Route path="parceiros/:id/editar" element={<ParceiroFormPage />} />

        {/* Módulo Oportunidades */}
        <Route path="oportunidades" element={<OportunidadesListPage />} />
        <Route path="oportunidades/novo" element={<OportunidadeFormPage />} />
        <Route path="oportunidades/:id" element={<OportunidadeDetailPage />} />
        <Route path="oportunidades/:id/editar" element={<OportunidadeFormPage />} />

        {/* Módulo de instrumentos jurídicos */}
        <Route path="instrumentos" element={<InstrumentosPage />} />
        <Route path="projetos" element={<ProjetosPage />} />

        {/* Módulo de gestão documental */}
        <Route path="documentos" element={<DocumentosPage />} />

        {/* Trilha de auditoria — o backend restringe a ADMIN e AUDITOR */}
        <Route path="auditorias" element={<AuditoriaPage />} />

        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}
