import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import api from '../services/api'
import { Target, TrendingUp, ArrowLeft, BookOpen, Award, MessageSquare, CheckCircle, AlertTriangle, AlertCircle, Brain, Zap, Shield } from 'lucide-react'

const Dashboard = () => {
  const { analysisId } = useParams()
  const [data, setData] = useState(null)
  const [courseProgress, setCourseProgress] = useState(0)
  const [testHistory, setTestHistory] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api.get(`/api/analysis/dashboard/${analysisId}`)
      .then(res => setData(res.data))
      .then(() => api.get(`/api/course-progress/overall/${analysisId}`))
      .then(res => setCourseProgress(res.data))
      .then(() => api.get('/api/interview/history'))
      .then(res => setTestHistory(res.data))
      .catch(err => {
        console.error('Dashboard fetch error:', err)
      })
      .finally(() => setLoading(false))
  }, [analysisId])

  const calculateReadinessScore = () => {
    if (testHistory.length === 0) return 0
    const avgScore = testHistory.reduce((acc, test) => acc + (test.score || 0), 0) / testHistory.length
    return Math.round(avgScore)
  }

  const getStrongAreas = () => {
    const topicScores = {}
    testHistory.forEach(test => {
      if (!topicScores[test.skillTopic]) {
        topicScores[test.skillTopic] = []
      }
      topicScores[test.skillTopic].push(test.score || 0)
    })

    const strongAreas = []
    Object.entries(topicScores).forEach(([topic, scores]) => {
      const avg = scores.reduce((a, b) => a + b, 0) / scores.length
      if (avg >= 70) strongAreas.push({ topic, avg: Math.round(avg) })
    })

    return strongAreas.sort((a, b) => b.avg - a.avg).slice(0, 3)
  }

  const getWeakAreas = () => {
    const topicScores = {}
    testHistory.forEach(test => {
      if (!topicScores[test.skillTopic]) {
        topicScores[test.skillTopic] = []
      }
      topicScores[test.skillTopic].push(test.score || 0)
    })

    const weakAreas = []
    Object.entries(topicScores).forEach(([topic, scores]) => {
      const avg = scores.reduce((a, b) => a + b, 0) / scores.length
      if (avg < 60) weakAreas.push({ topic, avg: Math.round(avg) })
    })

    return weakAreas.sort((a, b) => a.avg - b.avg).slice(0, 3)
  }

  const readinessScore = calculateReadinessScore()
  const strongAreas = getStrongAreas()
  const weakAreas = getWeakAreas()

  if (loading) return <div className="flex items-center justify-center min-h-screen"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div></div>
  if (!data) return <div className="flex items-center justify-center min-h-screen"><div className="card p-6 text-center"><AlertCircle className="mx-auto text-slate-400 mb-4" size={48} /><p className="text-slate-600">No analysis available yet. Upload a resume and complete analysis to view dashboard.</p></div></div>

  return (
    <div className="animate-fade-in">
      <Link to="/" className="text-blue-600 hover:text-blue-700 flex items-center mb-6 transition-colors">
        <ArrowLeft className="mr-2" size={20} /> Back
      </Link>
      
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-slate-900 mb-2">Dashboard</h1>
        <p className="text-slate-600">{data.jobTitle} at {data.companyName}</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-4 mb-8">
        <div className="stat-card bg-gradient-to-br from-blue-50 to-white border-blue-100">
          <div className="flex items-center justify-between mb-3">
            <Target size={28} className="text-blue-600"/>
            <div className="w-10 h-10 bg-blue-100 rounded-xl flex items-center justify-center">
              <Target size={16} className="text-blue-600"/>
            </div>
          </div>
          <p className="text-sm text-slate-600 font-medium">Match Score</p>
          <p className="text-3xl font-bold text-slate-900">{data.matchPercentage?.toFixed(1)}%</p>
        </div>
        
        <div className="stat-card bg-gradient-to-br from-emerald-50 to-white border-emerald-100">
          <div className="flex items-center justify-between mb-3">
            <TrendingUp size={28} className="text-emerald-600"/>
            <div className="w-10 h-10 bg-emerald-100 rounded-xl flex items-center justify-center">
              <TrendingUp size={16} className="text-emerald-600"/>
            </div>
          </div>
          <p className="text-sm text-slate-600 font-medium">Selection Probability</p>
          <p className="text-3xl font-bold text-slate-900">{data.selectionProbability?.toFixed(1)}%</p>
        </div>
        
        <div className="stat-card bg-gradient-to-br from-violet-50 to-white border-violet-100">
          <div className="flex items-center justify-between mb-3">
            <Brain size={28} className="text-violet-600"/>
            <div className="w-10 h-10 bg-violet-100 rounded-xl flex items-center justify-center">
              <Brain size={16} className="text-violet-600"/>
            </div>
          </div>
          <p className="text-sm text-slate-600 font-medium">Competency Level</p>
          <p className="text-3xl font-bold text-slate-900">{data.competencyLevel}</p>
        </div>
        
        <div className="stat-card bg-gradient-to-br from-amber-50 to-white border-amber-100">
          <div className="flex items-center justify-between mb-3">
            <Award size={28} className="text-amber-600"/>
            <div className="w-10 h-10 bg-amber-100 rounded-xl flex items-center justify-center">
              <Award size={16} className="text-amber-600"/>
            </div>
          </div>
          <p className="text-sm text-slate-600 font-medium">Course Progress</p>
          <p className="text-3xl font-bold text-slate-900">{courseProgress}%</p>
        </div>
        
        <div className="stat-card bg-gradient-to-br from-cyan-50 to-white border-cyan-100">
          <div className="flex items-center justify-between mb-3">
            <MessageSquare size={28} className="text-cyan-600"/>
            <div className="w-10 h-10 bg-cyan-100 rounded-xl flex items-center justify-center">
              <MessageSquare size={16} className="text-cyan-600"/>
            </div>
          </div>
          <p className="text-sm text-slate-600 font-medium">Interview Readiness</p>
          <p className="text-3xl font-bold text-slate-900">{readinessScore}%</p>
        </div>
      </div>

      <div className="grid md:grid-cols-2 gap-6 mb-6">
        <div className="card-gradient">
          <h2 className="text-xl font-semibold mb-4 text-slate-900 flex items-center">
            <CheckCircle className="text-emerald-600 mr-2" size={24} />
            Matching Skills
          </h2>
          <div className="flex flex-wrap gap-2">
            {data.matchingSkills?.map((skill, i) => (
              <span key={i} className="px-4 py-2 bg-emerald-100 text-emerald-700 rounded-full text-sm font-medium hover:bg-emerald-200 transition-colors">{skill}</span>
            ))}
          </div>
        </div>
        
        <div className="card-gradient">
          <h2 className="text-xl font-semibold mb-4 text-slate-900 flex items-center">
            <AlertTriangle className="text-amber-600 mr-2" size={24} />
            Missing Skills
          </h2>
          <div className="space-y-2">
            {data.missingSkills?.map((skill, i) => (
              <div key={i} className="flex justify-between items-center p-3 bg-amber-50 rounded-xl border border-amber-100 hover:bg-amber-100 transition-colors">
                <span className="font-medium text-slate-900">{skill.skillName}</span>
                <span className="badge-warning">{skill.importanceLevel}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      <div className="grid md:grid-cols-2 gap-6 mb-6">
        <div className="card-gradient">
          <h2 className="text-xl font-semibold mb-4 text-slate-900 flex items-center">
            <Shield className="text-emerald-600 mr-2" size={24} />
            Strong Areas
          </h2>
          {strongAreas.length === 0 ? (
            <p className="text-slate-600">Take more tests to identify your strengths</p>
          ) : (
            <div className="space-y-2">
              {strongAreas.map((area, i) => (
                <div key={i} className="flex justify-between items-center p-3 bg-emerald-50 rounded-xl border border-emerald-100 hover:bg-emerald-100 transition-colors">
                  <span className="font-medium text-slate-900">{area.topic}</span>
                  <span className="text-emerald-600 font-bold">{area.avg}%</span>
                </div>
              ))}
            </div>
          )}
        </div>
        
        <div className="card-gradient">
          <h2 className="text-xl font-semibold mb-4 text-slate-900 flex items-center">
            <Zap className="text-amber-600 mr-2" size={24} />
            Areas to Improve
          </h2>
          {weakAreas.length === 0 ? (
            <p className="text-slate-600">No weak areas identified. Complete interview preparation tests to see your performance.</p>
          ) : (
            <div className="space-y-2">
              {weakAreas.map((area, i) => (
                <div key={i} className="flex justify-between items-center p-3 bg-amber-50 rounded-xl border border-amber-100 hover:bg-amber-100 transition-colors">
                  <span className="font-medium text-slate-900">{area.topic}</span>
                  <span className="text-amber-600 font-bold">{area.avg}%</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      <div className="grid md:grid-cols-3 gap-6">
        <Link to={`/roadmap/${analysisId}`} className="card-gradient hover:shadow-lg hover:-translate-y-1 transition-all duration-300 cursor-pointer group">
          <div className="flex items-center mb-4">
            <div className="w-12 h-12 bg-gradient-to-br from-blue-600 to-blue-700 rounded-xl flex items-center justify-center shadow-lg shadow-blue-500/30 group-hover:shadow-xl group-hover:shadow-blue-500/40 transition-all">
              <BookOpen size={24} className="text-white"/>
            </div>
            <div className="ml-4">
              <h2 className="text-xl font-semibold text-slate-900">Learning Roadmap</h2>
              <p className="text-sm text-slate-600">View your personalized learning path</p>
            </div>
          </div>
        </Link>
        
        <Link to={`/progress/${analysisId}`} className="card-gradient hover:shadow-lg hover:-translate-y-1 transition-all duration-300 cursor-pointer group">
          <div className="flex items-center mb-4">
            <div className="w-12 h-12 bg-gradient-to-br from-violet-600 to-violet-700 rounded-xl flex items-center justify-center shadow-lg shadow-violet-500/30 group-hover:shadow-xl group-hover:shadow-violet-500/40 transition-all">
              <Award size={24} className="text-white"/>
            </div>
            <div className="ml-4">
              <h2 className="text-xl font-semibold text-slate-900">Course Progress</h2>
              <p className="text-sm text-slate-600">Track your learning and upload certificates</p>
            </div>
          </div>
        </Link>
        
        <Link to="/interview" className="card-gradient hover:shadow-lg hover:-translate-y-1 transition-all duration-300 cursor-pointer group">
          <div className="flex items-center mb-4">
            <div className="w-12 h-12 bg-gradient-to-br from-cyan-600 to-cyan-700 rounded-xl flex items-center justify-center shadow-lg shadow-cyan-500/30 group-hover:shadow-xl group-hover:shadow-cyan-500/40 transition-all">
              <MessageSquare size={24} className="text-white"/>
            </div>
            <div className="ml-4">
              <h2 className="text-xl font-semibold text-slate-900">Interview Prep</h2>
              <p className="text-sm text-slate-600">Practice with mock tests</p>
            </div>
          </div>
        </Link>
      </div>
    </div>
  )
}
export default Dashboard
