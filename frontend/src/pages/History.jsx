import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'
import { History as HistoryIcon, ArrowRight, Search, Calendar, Building2, FileText, Target, TrendingUp } from 'lucide-react'

const History = () => {
  const [history, setHistory] = useState([])
  const [filteredHistory, setFilteredHistory] = useState([])
  const [loading, setLoading] = useState(true)
  const [searchTerm, setSearchTerm] = useState('')
  const navigate = useNavigate()

  useEffect(() => {
    api.get('/api/history').then(res => { 
      setHistory(res.data)
      setFilteredHistory(res.data)
      setLoading(false) 
    })
  }, [])

  useEffect(() => {
    if (searchTerm) {
      const filtered = history.filter(item => 
        item.jobTitle.toLowerCase().includes(searchTerm.toLowerCase()) ||
        item.companyName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        item.resumeFileName.toLowerCase().includes(searchTerm.toLowerCase())
      )
      setFilteredHistory(filtered)
    } else {
      setFilteredHistory(history)
    }
  }, [searchTerm, history])

  if (loading) return <div className="flex items-center justify-center min-h-screen"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div></div>

  return (
    <div className="animate-fade-in">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-slate-900 mb-2 flex items-center gap-3">
          <div className="w-12 h-12 bg-gradient-to-br from-blue-600 to-blue-700 rounded-xl flex items-center justify-center shadow-lg shadow-blue-500/30">
            <HistoryIcon size={24} className="text-white"/>
          </div>
          Analysis History
        </h1>
        <p className="text-slate-600">View your past resume analyses and job matches</p>
      </div>

      {/* Search Bar */}
      <div className="card-gradient mb-6">
        <div className="relative">
          <Search className="absolute left-4 top-1/2 transform -translate-y-1/2 text-slate-400" size={20} />
          <input
            type="text"
            placeholder="Search by job title, company, or resume name..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="input-field pl-12"
          />
        </div>
      </div>
      
      {filteredHistory.length === 0 ? (
        <div className="card-gradient text-center py-16">
          <div className="w-16 h-16 bg-slate-100 rounded-2xl flex items-center justify-center mx-auto mb-4">
            <FileText size={32} className="text-slate-400"/>
          </div>
          <p className="text-slate-600 mb-2">
            {searchTerm ? 'No analyses found matching your search.' : 'No analyses yet.'}
          </p>
          <p className="text-sm text-slate-500">
            {searchTerm ? 'Try a different search term.' : 'Upload your first resume to get started!'}
          </p>
        </div>
      ) : (
        <div className="grid gap-4">
          {filteredHistory.map((item, index) => (
            <div 
              key={item.analysisId} 
              className="card-gradient hover:shadow-lg hover:-translate-y-1 transition-all duration-300 cursor-pointer animate-slide-up group"
              style={{ animationDelay: `${index * 100}ms` }}
              onClick={() => navigate(`/dashboard/${item.analysisId}`)}
            >
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-4 flex-1">
                  <div className="w-14 h-14 bg-gradient-to-br from-blue-600 to-blue-700 rounded-xl flex items-center justify-center shadow-lg shadow-blue-500/30 group-hover:shadow-xl group-hover:shadow-blue-500/40 transition-all">
                    <Target size={28} className="text-white"/>
                  </div>
                  <div className="flex-1">
                    <h3 className="font-semibold text-lg text-slate-900 mb-1">{item.jobTitle}</h3>
                    <div className="flex items-center gap-4 text-sm text-slate-600 mb-1">
                      <span className="flex items-center gap-1">
                        <Building2 size={16} className="text-blue-600"/>
                        {item.companyName}
                      </span>
                      <span className="flex items-center gap-1">
                        <FileText size={16} className="text-slate-400"/>
                        {item.resumeFileName}
                      </span>
                    </div>
                    <div className="flex items-center gap-1 text-xs text-slate-500">
                      <Calendar size={14} className="text-slate-400"/>
                      {new Date(item.createdAt).toLocaleDateString()}
                    </div>
                  </div>
                </div>
                <div className="flex items-center gap-6">
                  <div className="text-right">
                    <div className="flex items-center gap-2 mb-1">
                      <TrendingUp size={20} className="text-emerald-600"/>
                      <p className="text-3xl font-bold text-slate-900">{item.matchPercentage?.toFixed(1)}%</p>
                    </div>
                    <p className="text-sm text-slate-600">Match Score</p>
                  </div>
                  <div className="w-12 h-12 bg-gradient-to-br from-slate-100 to-slate-50 rounded-xl flex items-center justify-center group-hover:from-blue-100 group-hover:to-blue-50 transition-all">
                    <ArrowRight size={24} className="text-slate-400 group-hover:text-blue-600 transition-colors"/>
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
export default History
