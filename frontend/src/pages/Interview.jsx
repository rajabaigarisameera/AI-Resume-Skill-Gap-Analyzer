import { useState, useEffect } from 'react'
import api from '../services/api'
import { MessageSquare, Play, BookOpen, Brain, Clock, Target, TrendingUp } from 'lucide-react'
import TestTaking from './TestTaking'

const Interview = () => {
  const [category, setCategory] = useState('Technical')
  const [skillTopic, setSkillTopic] = useState('')
  const [difficulty, setDifficulty] = useState('')
  const [questions, setQuestions] = useState([])
  const [testHistory, setTestHistory] = useState([])
  const [loading, setLoading] = useState(false)
  const [testMode, setTestMode] = useState(false)

  const technicalTopics = [
    'Java', 'Advanced Java', 'OOP', 'Spring', 'Spring Boot', 'Hibernate', 'JPA',
    'Microservices', 'REST APIs', 'SQL', 'MySQL', 'DBMS', 'Operating Systems',
    'Computer Networks', 'Data Structures', 'Algorithms', 'System Design',
    'Design Patterns', 'Docker', 'Kubernetes', 'AWS', 'Azure', 'Git', 'GitHub',
    'Maven', 'JUnit', 'React', 'JavaScript', 'HTML', 'CSS'
  ]

  const aptitudeTopics = [
    'Quantitative Aptitude', 'Logical Reasoning', 'Verbal Ability', 'Percentages',
    'Profit and Loss', 'Time and Work', 'Probability', 'Permutation & Combination',
    'Number Series', 'Data Interpretation', 'Puzzles'
  ]

  const fetchQuestions = () => {
    setLoading(true)
    const params = new URLSearchParams({ category })
    if (skillTopic) params.append('skillTopic', skillTopic)
    if (difficulty) params.append('difficultyLevel', difficulty)

    api.get(`/api/interview/questions?${params}`)
      .then(res => {
        setQuestions(res.data)
        setTestMode(true)
      })
      .catch(err => {
        console.error('Fetch questions error:', err)
        if (err.response?.status === 401) {
          alert('Please login to start a test')
        } else if (err.response?.status === 500) {
          alert('Server error. Please try again later.')
        } else {
          alert('Unable to load questions. Please try again.')
        }
      })
      .finally(() => setLoading(false))
  }

  const exitTest = () => {
    setTestMode(false)
    setQuestions([])
    fetchHistory()
  }

  const fetchHistory = () => {
    api.get('/api/interview/history')
      .then(res => setTestHistory(res.data))
      .catch(err => {
        console.error('Fetch history error:', err)
        if (err.response?.status === 401) {
          setTestHistory([])
        } else {
          setTestHistory([])
        }
      })
  }

  useEffect(() => { fetchHistory() }, [])

  const topics = category === 'Technical' ? technicalTopics : aptitudeTopics

  if (testMode && questions.length > 0) {
    return <TestTaking 
      questions={questions} 
      category={category}
      skillTopic={skillTopic}
      difficulty={difficulty}
      onExit={exitTest}
    />
  }

  return (
    <div className="animate-fade-in">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-slate-900 mb-2 flex items-center gap-3">
          <div className="w-12 h-12 bg-gradient-to-br from-blue-600 to-blue-700 rounded-xl flex items-center justify-center shadow-lg shadow-blue-500/30">
            <MessageSquare size={24} className="text-white"/>
          </div>
          Interview Preparation
        </h1>
        <p className="text-slate-600">Practice with mock tests to improve your interview skills</p>
      </div>

      <div className="card-gradient mb-6">
        <h2 className="text-xl font-semibold text-slate-900 mb-6">Select Category</h2>
        <div className="grid md:grid-cols-2 gap-4 mb-8">
          <button
            onClick={() => { setCategory('Technical'); setSkillTopic('') }}
            className={`p-6 rounded-2xl border-2 transition-all duration-300 group ${
              category === 'Technical' 
                ? 'border-blue-600 bg-gradient-to-br from-blue-50 to-white shadow-lg shadow-blue-500/20' 
                : 'border-slate-200 hover:border-blue-300 hover:shadow-md'
            }`}
          >
            <div className="flex items-center gap-4">
              <div className={`w-14 h-14 rounded-xl flex items-center justify-center transition-all ${
                category === 'Technical' 
                  ? 'bg-gradient-to-br from-blue-600 to-blue-700 shadow-lg shadow-blue-500/30' 
                  : 'bg-slate-100 group-hover:bg-blue-100'
              }`}>
                <BookOpen size={28} className={category === 'Technical' ? 'text-white' : 'text-slate-600 group-hover:text-blue-600'}/>
              </div>
              <div className="text-left">
                <p className="font-semibold text-slate-900 text-lg">Technical</p>
                <p className="text-sm text-slate-600">Programming & Technologies</p>
              </div>
            </div>
          </button>
          <button
            onClick={() => { setCategory('Aptitude'); setSkillTopic('') }}
            className={`p-6 rounded-2xl border-2 transition-all duration-300 group ${
              category === 'Aptitude' 
                ? 'border-violet-600 bg-gradient-to-br from-violet-50 to-white shadow-lg shadow-violet-500/20' 
                : 'border-slate-200 hover:border-violet-300 hover:shadow-md'
            }`}
          >
            <div className="flex items-center gap-4">
              <div className={`w-14 h-14 rounded-xl flex items-center justify-center transition-all ${
                category === 'Aptitude' 
                  ? 'bg-gradient-to-br from-violet-600 to-violet-700 shadow-lg shadow-violet-500/30' 
                  : 'bg-slate-100 group-hover:bg-violet-100'
              }`}>
                <Brain size={28} className={category === 'Aptitude' ? 'text-white' : 'text-slate-600 group-hover:text-violet-600'}/>
              </div>
              <div className="text-left">
                <p className="font-semibold text-slate-900 text-lg">Aptitude</p>
                <p className="text-sm text-slate-600">Quantitative & Logical</p>
              </div>
            </div>
          </button>
        </div>

        <h2 className="text-xl font-semibold text-slate-900 mb-4">Select Topic</h2>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-3 mb-6">
          {topics.map((topic, index) => (
            <button
              key={topic}
              onClick={() => setSkillTopic(topic)}
              className={`p-3 text-sm rounded-xl border transition-all duration-200 animate-slide-up ${
                skillTopic === topic 
                  ? 'border-blue-600 bg-gradient-to-br from-blue-50 to-white text-blue-700 font-semibold shadow-md' 
                  : 'border-slate-200 hover:border-blue-300 hover:bg-slate-50'
              }`}
              style={{ animationDelay: `${index * 50}ms` }}
            >
              {topic}
            </button>
          ))}
        </div>

        <div className="flex gap-4">
          <select 
            value={difficulty} 
            onChange={e => setDifficulty(e.target.value)} 
            className="input-field flex-1"
          >
            <option value="">All Levels</option>
            <option value="Easy">Easy</option>
            <option value="Medium">Medium</option>
            <option value="Hard">Hard</option>
            <option value="Advanced">Advanced</option>
          </select>
          <button 
            onClick={fetchQuestions} 
            disabled={loading} 
            className="btn-primary flex items-center justify-center min-w-[160px]"
          >
            {loading ? (
              <>
                <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-current mr-2"></div>
                Loading...
              </>
            ) : (
              <>
                <Play size={20} className="mr-2"/>Start Test
              </>
            )}
          </button>
        </div>
      </div>

      <div className="card-gradient">
        <h2 className="text-xl font-semibold text-slate-900 mb-6 flex items-center gap-2">
          <Clock size={24} className="text-blue-600"/>
          Test History
        </h2>
        {testHistory.length === 0 ? (
          <div className="text-center py-8">
            <Target className="mx-auto text-slate-400 mb-4" size={48} />
            <p className="text-slate-600">No tests taken yet. Start practicing to track your progress!</p>
          </div>
        ) : (
          <div className="space-y-3">
            {testHistory.map((test, i) => (
              <div key={i} className="flex justify-between items-center p-4 bg-gradient-to-r from-slate-50 to-white rounded-xl border border-slate-200 hover:border-blue-300 hover:shadow-md transition-all duration-300">
                <div className="flex items-center gap-4">
                  <div className="w-10 h-10 bg-gradient-to-br from-blue-100 to-blue-50 rounded-lg flex items-center justify-center">
                    <TrendingUp size={20} className="text-blue-600"/>
                  </div>
                  <div>
                    <span className="font-semibold text-slate-900">{test.skillTopic}</span>
                    <span className="text-sm text-slate-600 ml-2">({test.totalQuestions} questions)</span>
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  <span className={`px-3 py-1 rounded-full text-xs font-bold ${
                    test.score >= 70 ? 'bg-emerald-100 text-emerald-700' :
                    test.score >= 50 ? 'bg-amber-100 text-amber-700' :
                    'bg-red-100 text-red-700'
                  }`}>
                    {test.score >= 70 ? 'Excellent' : test.score >= 50 ? 'Good' : 'Needs Improvement'}
                  </span>
                  <span className="font-bold text-blue-600 text-lg">{test.score?.toFixed(1)}%</span>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
export default Interview
