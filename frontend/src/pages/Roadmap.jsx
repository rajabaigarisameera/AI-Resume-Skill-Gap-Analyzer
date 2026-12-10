import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import api from '../services/api'
import { BookOpen, AlertCircle, GraduationCap, Clock, Target, ExternalLink, ChevronRight } from 'lucide-react'

const Roadmap = () => {
  const { analysisId } = useParams()
  const [roadmap, setRoadmap] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get(`/api/roadmap/${analysisId}`)
      .then(res => setRoadmap(res.data))
      .catch(err => {
        setError(err.response?.data?.message || 'Failed to load roadmap. Please try again.')
        console.error('Roadmap fetch error:', err)
      })
      .finally(() => setLoading(false))
  }, [analysisId])

  const formatLearningSteps = (steps) => {
    if (!steps) return null
    
    const sections = steps.split('\n\n')
    return sections.map((section, idx) => {
      const lines = section.split('\n').filter(line => line.trim())
      if (lines.length === 0) return null
      
      const title = lines[0]
      const content = lines.slice(1)
      
      return (
        <div key={idx} className="mb-4">
          <h4 className="font-semibold text-sm mb-2 text-slate-900">{title}</h4>
          <ul className="space-y-1 text-sm text-slate-700">
            {content.map((line, i) => (
              <li key={i} className="ml-4">{line}</li>
            ))}
          </ul>
        </div>
      )
    })
  }

  if (loading) return <div className="flex items-center justify-center min-h-screen"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div></div>
  if (error) return <div className="flex items-center justify-center min-h-screen"><div className="card p-6 text-center"><AlertCircle className="mx-auto text-red-500 mb-4" size={48} /><p className="text-red-600">{error}</p></div></div>
  if (!roadmap) return <div className="flex items-center justify-center min-h-screen"><div className="card p-6 text-center"><AlertCircle className="mx-auto text-slate-400 mb-4" size={48} /><p className="text-slate-600">Upload a resume and provide a job description to generate a personalized roadmap.</p></div></div>
  if (!roadmap.roadmapItems || roadmap.roadmapItems.length === 0) return <div className="flex items-center justify-center min-h-screen"><div className="card p-6 text-center"><AlertCircle className="mx-auto text-slate-400 mb-4" size={48} /><p className="text-slate-600">Unable to generate roadmap because no skills were extracted from the resume or job description.</p></div></div>

  return (
    <div className="animate-fade-in">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-slate-900 mb-2">Learning Roadmap</h1>
        <p className="text-slate-600">Personalized learning plan based on your missing skills</p>
      </div>
      
      <div className="space-y-6">
        {roadmap.roadmapItems?.map((item, index) => (
          <div key={item.id} className="card-gradient animate-slide-up" style={{ animationDelay: `${index * 100}ms` }}>
            {/* Skill Header */}
            <div className="flex items-start justify-between mb-6 pb-6 border-b border-slate-100">
              <div className="flex items-center gap-4">
                <div className="w-14 h-14 bg-gradient-to-br from-blue-600 to-blue-700 rounded-2xl flex items-center justify-center shadow-lg shadow-blue-500/30">
                  <Target size={28} className="text-white"/>
                </div>
                <div>
                  <h3 className="text-2xl font-bold text-slate-900">{item.skillName}</h3>
                  <div className="flex items-center gap-4 mt-2 text-sm text-slate-600">
                    <span className="flex items-center gap-1">
                      <Clock size={16} className="text-blue-600"/>
                      {item.estimatedHours} hours
                    </span>
                  </div>
                </div>
              </div>
              <div className="hidden md:block">
                <div className="w-12 h-12 bg-gradient-to-br from-violet-100 to-violet-50 rounded-xl flex items-center justify-center border border-violet-200">
                  <span className="text-violet-700 font-bold text-lg">{index + 1}</span>
                </div>
              </div>
            </div>

            {/* Learning Path Section */}
            <div className="mb-6">
              <div className="flex items-center gap-2 mb-4">
                <GraduationCap size={20} className="text-blue-600"/>
                <h4 className="font-semibold text-slate-900">Learning Path</h4>
              </div>
              <div className="bg-gradient-to-br from-blue-50 to-white p-6 rounded-2xl border border-blue-100">
                {formatLearningSteps(item.learningSteps)}
              </div>
            </div>

            {/* Learning Resources Section */}
            <div>
              <div className="flex items-center gap-2 mb-4">
                <BookOpen size={20} className="text-blue-600"/>
                <h4 className="font-semibold text-slate-900">Learning Resources</h4>
              </div>
              <div className="space-y-3">
                {item.learningResources && typeof item.learningResources === 'string' ? (
                  JSON.parse(item.learningResources).map((resource, i) => (
                    <a 
                      key={i} 
                      href={resource.url} 
                      target="_blank" 
                      rel="noopener noreferrer" 
                      className="block p-4 bg-gradient-to-r from-slate-50 to-white rounded-xl border border-slate-200 hover:border-blue-300 hover:shadow-lg hover:shadow-blue-500/10 transition-all duration-300 group"
                    >
                      <div className="flex items-start justify-between mb-2">
                        <div className="flex items-center gap-3">
                          <div className="w-10 h-10 bg-gradient-to-br from-slate-100 to-slate-50 rounded-lg flex items-center justify-center group-hover:from-blue-100 group-hover:to-blue-50 transition-colors">
                            <ExternalLink size={18} className="text-slate-600 group-hover:text-blue-600 transition-colors"/>
                          </div>
                          <div>
                            <span className="font-semibold text-slate-900 group-hover:text-blue-600 transition-colors">{resource.title}</span>
                            <p className="text-xs text-slate-500 mt-1">{resource.platform}</p>
                          </div>
                        </div>
                        <span className={`px-3 py-1 rounded-full text-xs font-bold ${
                          resource.type === 'FREE' ? 'bg-emerald-100 text-emerald-700' : 'bg-amber-100 text-amber-700'
                        }`}>
                          {resource.type}
                        </span>
                      </div>
                      <div className="text-xs text-slate-500 ml-13">
                        <span className="font-medium">Duration:</span> {resource.duration}
                      </div>
                    </a>
                  ))
                ) : (
                  <p className="text-sm text-slate-500 p-4 bg-slate-50 rounded-xl">No resources available</p>
                )}
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
export default Roadmap
