import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import api from '../services/api'
import { TrendingUp, Award, Target, Upload, CheckCircle, AlertCircle, FileText, Trash2, Circle } from 'lucide-react'

const Progress = () => {
  const { analysisId } = useParams()
  const [courseProgress, setCourseProgress] = useState([])
  const [overallProgress, setOverallProgress] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [uploading, setUploading] = useState(null)

  useEffect(() => {
    if (analysisId) {
      loadProgress()
    }
  }, [analysisId])

  const loadProgress = () => {
    setLoading(true)
    api.get(`/api/course-progress/analysis/${analysisId}`)
      .then(res => {
        setCourseProgress(res.data)
        return api.get(`/api/course-progress/overall/${analysisId}`)
      })
      .then(res => setOverallProgress(res.data))
      .catch(err => {
        setError(err.response?.data?.message || 'Failed to load progress')
        console.error('Progress fetch error:', err)
      })
      .finally(() => setLoading(false))
  }

  const handleCertificateUpload = async (progressId, file) => {
    setUploading(progressId)
    const formData = new FormData()
    formData.append('file', file)

    try {
      await api.post(`/api/course-progress/${progressId}/certificate`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      loadProgress()
    } catch (err) {
      setError('Failed to upload certificate')
      console.error('Certificate upload error:', err)
    } finally {
      setUploading(null)
    }
  }

  const handleDeleteCertificate = async (progressId) => {
    try {
      await api.delete(`/api/course-progress/${progressId}/certificate`)
      loadProgress()
    } catch (err) {
      setError('Failed to delete certificate')
      console.error('Certificate delete error:', err)
    }
  }

  if (loading) return <div className="flex items-center justify-center min-h-screen"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div></div>
  if (error) return <div className="flex items-center justify-center min-h-screen"><div className="card p-6 text-center"><AlertCircle className="mx-auto text-red-500 mb-4" size={48} /><p className="text-red-600">{error}</p></div></div>

  const completedCount = courseProgress.filter(p => p.completionStatus === 'COMPLETED').length
  const totalCount = courseProgress.length

  const CircularProgress = ({ percentage, size = 120, strokeWidth = 8 }) => {
    const radius = (size - strokeWidth) / 2
    const circumference = radius * 2 * Math.PI
    const offset = circumference - (percentage / 100) * circumference

    return (
      <div className="relative" style={{ width: size, height: size }}>
        <svg
          width={size}
          height={size}
          className="transform -rotate-90"
        >
          <circle
            cx={size / 2}
            cy={size / 2}
            r={radius}
            stroke="#e2e8f0"
            strokeWidth={strokeWidth}
            fill="none"
          />
          <circle
            cx={size / 2}
            cy={size / 2}
            r={radius}
            stroke="url(#gradient)"
            strokeWidth={strokeWidth}
            fill="none"
            strokeLinecap="round"
            strokeDasharray={circumference}
            strokeDashoffset={offset}
            className="transition-all duration-500"
          />
          <defs>
            <linearGradient id="gradient" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" stopColor="#2563eb" />
              <stop offset="100%" stopColor="#3b82f6" />
            </linearGradient>
          </defs>
        </svg>
        <div className="absolute inset-0 flex items-center justify-center">
          <span className="text-2xl font-bold text-slate-900">{percentage}%</span>
        </div>
      </div>
    )
  }

  return (
    <div className="animate-fade-in">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-slate-900 mb-2">Course Progress</h1>
        <p className="text-slate-600">Track your learning journey and upload certificates</p>
      </div>

      {/* Overall Progress */}
      <div className="stat-card bg-gradient-to-br from-blue-50 to-white border-blue-100 mb-8">
        <div className="flex items-center justify-between">
          <div className="flex-1">
            <h2 className="text-xl font-semibold text-slate-900 mb-2 flex items-center gap-2">
              <Award size={24} className="text-blue-600"/>
              Overall Progress
            </h2>
            <p className="text-sm text-slate-600 mb-4">{completedCount} of {totalCount} courses completed</p>
            <div className="w-full bg-slate-200 rounded-full h-3">
              <div 
                className="bg-gradient-to-r from-blue-600 to-blue-700 h-3 rounded-full transition-all duration-500 shadow-lg shadow-blue-500/30" 
                style={{ width: `${overallProgress}%` }}
              ></div>
            </div>
          </div>
          <div className="ml-8">
            <CircularProgress percentage={overallProgress} size={140} strokeWidth={10} />
          </div>
        </div>
      </div>

      {/* Course Progress List */}
      <div className="space-y-4">
        {courseProgress.length === 0 ? (
          <div className="card-gradient text-center py-12">
            <AlertCircle className="mx-auto text-slate-400 mb-4" size={48} />
            <p className="text-slate-600">Complete resume analysis to track learning progress.</p>
          </div>
        ) : (
          courseProgress.map((course, index) => (
            <div key={course.id} className="card-gradient animate-slide-up" style={{ animationDelay: `${index * 100}ms` }}>
              <div className="flex justify-between items-start mb-4">
                <div className="flex-1">
                  <div className="flex items-center gap-3 mb-2">
                    <div className="w-12 h-12 bg-gradient-to-br from-violet-600 to-violet-700 rounded-xl flex items-center justify-center shadow-lg shadow-violet-500/30">
                      <Target size={24} className="text-white"/>
                    </div>
                    <div>
                      <h3 className="text-lg font-semibold text-slate-900">{course.skillName}</h3>
                      <p className="text-sm text-slate-600">{course.courseName}</p>
                    </div>
                  </div>
                  <div className="flex items-center gap-4 text-xs text-slate-500">
                    <span className="px-2 py-1 bg-slate-100 rounded-lg">Difficulty: {course.difficultyLevel}</span>
                    <span className="px-2 py-1 bg-slate-100 rounded-lg">Est. Hours: {course.estimatedHours}</span>
                  </div>
                </div>
                <div className="flex flex-col items-center gap-2">
                  <CircularProgress percentage={course.completionPercentage} size={80} strokeWidth={6} />
                  <span className={`px-3 py-1 rounded-full text-xs font-bold ${
                    course.completionStatus === 'COMPLETED' ? 'bg-emerald-100 text-emerald-700' :
                    course.completionStatus === 'IN_PROGRESS' ? 'bg-amber-100 text-amber-700' :
                    'bg-slate-100 text-slate-700'
                  }`}>
                    {course.completionStatus}
                  </span>
                </div>
              </div>

              <div className="mb-4">
                <div className="w-full bg-slate-200 rounded-full h-2">
                  <div 
                    className="bg-gradient-to-r from-blue-600 to-blue-700 h-2 rounded-full transition-all duration-500" 
                    style={{ width: `${course.completionPercentage}%` }}
                  ></div>
                </div>
                <p className="text-xs text-slate-600 mt-1">{course.completionPercentage}% Complete</p>
              </div>

              {/* Certificate Section */}
              <div className="border-t border-slate-100 pt-4">
                {course.certificatePath ? (
                  <div className="flex items-center justify-between p-4 bg-emerald-50 rounded-xl border border-emerald-100">
                    <div className="flex items-center gap-3">
                      <div className="w-10 h-10 bg-emerald-100 rounded-lg flex items-center justify-center">
                        <CheckCircle className="text-emerald-600" size={20} />
                      </div>
                      <div>
                        <p className="text-sm font-semibold text-emerald-700">Certificate Uploaded</p>
                        <p className="text-xs text-slate-600">
                          {course.completedAt ? new Date(course.completedAt).toLocaleDateString() : ''}
                        </p>
                      </div>
                    </div>
                    <button
                      onClick={() => handleDeleteCertificate(course.id)}
                      className="text-red-600 hover:text-red-700 hover:bg-red-50 px-3 py-2 rounded-lg transition-colors text-sm flex items-center"
                    >
                      <Trash2 size={16} className="mr-1" /> Delete
                    </button>
                  </div>
                ) : (
                  <div className="flex items-center gap-2">
                    <input
                      type="file"
                      id={`certificate-${course.id}`}
                      className="hidden"
                      accept=".pdf,.jpg,.jpeg,.png"
                      onChange={(e) => {
                        if (e.target.files[0]) {
                          handleCertificateUpload(course.id, e.target.files[0])
                        }
                      }}
                    />
                    <label
                      htmlFor={`certificate-${course.id}`}
                      className={`btn-secondary text-sm flex items-center cursor-pointer ${uploading === course.id ? 'opacity-50 cursor-not-allowed' : ''}`}
                    >
                      {uploading === course.id ? (
                        <>
                          <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-current mr-2"></div>
                          Uploading...
                        </>
                      ) : (
                        <>
                          <Upload size={16} className="mr-2" />
                          Upload Certificate
                        </>
                      )}
                    </label>
                  </div>
                )}
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  )
}
export default Progress
