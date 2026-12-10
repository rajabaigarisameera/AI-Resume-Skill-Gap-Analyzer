import { useEffect, useState } from 'react'
import { useAuth } from '../context/AuthContext'
import api from '../services/api'
import { User, Mail, Phone, Globe, Linkedin, Github, Briefcase, Award, Edit2, X, Check } from 'lucide-react'

const Profile = () => {
  const { user } = useAuth()
  const [profile, setProfile] = useState(null)
  const [editing, setEditing] = useState(false)
  const [formData, setFormData] = useState({})
  const [stats, setStats] = useState({ totalAnalyses: 0, avgMatchScore: 0, totalTests: 0, avgTestScore: 0 })

  useEffect(() => {
    api.get('/api/users/profile').then(res => {
      setProfile(res.data)
      setFormData(res.data)
    })
    
    // Fetch user statistics
    api.get('/api/users/stats').then(res => {
      setStats(res.data)
    }).catch(() => {
      // If stats endpoint doesn't exist, set default values
      setStats({ totalAnalyses: 0, avgMatchScore: 0, totalTests: 0, avgTestScore: 0 })
    })
  }, [])

  const handleSave = () => {
    api.put('/api/users/profile', formData).then(res => {
      setProfile(res.data)
      setEditing(false)
    })
  }

  if (!profile) return <div className="flex items-center justify-center min-h-screen"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div></div>

  return (
    <div className="animate-fade-in">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-slate-900 mb-2">Profile</h1>
        <p className="text-slate-600">Manage your personal information and view your statistics</p>
      </div>

      {/* Profile Header */}
      <div className="card-gradient mb-6">
        <div className="flex items-start justify-between">
          <div className="flex items-center gap-6">
            <div className="w-24 h-24 bg-gradient-to-br from-blue-600 to-blue-700 rounded-2xl flex items-center justify-center shadow-lg shadow-blue-500/30">
              <span className="text-white text-4xl font-bold">{profile.firstName?.[0] || 'U'}</span>
            </div>
            <div>
              <h2 className="text-2xl font-bold text-slate-900">{profile.firstName} {profile.lastName}</h2>
              <p className="text-slate-600 flex items-center gap-2 mt-1">
                <Mail size={16} className="text-blue-600"/>
                {profile.email}
              </p>
              <div className="flex items-center gap-4 mt-2">
                {profile.linkedinUrl && (
                  <a href={profile.linkedinUrl} target="_blank" rel="noopener noreferrer" className="text-blue-600 hover:text-blue-700 flex items-center gap-1 text-sm">
                    <Linkedin size={16}/> LinkedIn
                  </a>
                )}
                {profile.githubUrl && (
                  <a href={profile.githubUrl} target="_blank" rel="noopener noreferrer" className="text-slate-600 hover:text-slate-700 flex items-center gap-1 text-sm">
                    <Github size={16}/> GitHub
                  </a>
                )}
              </div>
            </div>
          </div>
          {!editing && (
            <button onClick={() => setEditing(true)} className="btn-primary flex items-center gap-2">
              <Edit2 size={18}/> Edit Profile
            </button>
          )}
        </div>
      </div>

      {/* Statistics */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
        <div className="stat-card bg-gradient-to-br from-blue-50 to-white border-blue-100">
          <div className="flex items-center gap-3 mb-2">
            <div className="w-10 h-10 bg-blue-100 rounded-lg flex items-center justify-center">
              <Briefcase size={20} className="text-blue-600"/>
            </div>
            <p className="text-sm text-slate-600 font-medium">Analyses</p>
          </div>
          <p className="text-2xl font-bold text-slate-900">{stats.totalAnalyses}</p>
        </div>
        <div className="stat-card bg-gradient-to-br from-emerald-50 to-white border-emerald-100">
          <div className="flex items-center gap-3 mb-2">
            <div className="w-10 h-10 bg-emerald-100 rounded-lg flex items-center justify-center">
              <Award size={20} className="text-emerald-600"/>
            </div>
            <p className="text-sm text-slate-600 font-medium">Avg Match</p>
          </div>
          <p className="text-2xl font-bold text-slate-900">{stats.avgMatchScore.toFixed(1)}%</p>
        </div>
        <div className="stat-card bg-gradient-to-br from-violet-50 to-white border-violet-100">
          <div className="flex items-center gap-3 mb-2">
            <div className="w-10 h-10 bg-violet-100 rounded-lg flex items-center justify-center">
              <User size={20} className="text-violet-600"/>
            </div>
            <p className="text-sm text-slate-600 font-medium">Tests Taken</p>
          </div>
          <p className="text-2xl font-bold text-slate-900">{stats.totalTests}</p>
        </div>
        <div className="stat-card bg-gradient-to-br from-amber-50 to-white border-amber-100">
          <div className="flex items-center gap-3 mb-2">
            <div className="w-10 h-10 bg-amber-100 rounded-lg flex items-center justify-center">
              <Award size={20} className="text-amber-600"/>
            </div>
            <p className="text-sm text-slate-600 font-medium">Avg Test Score</p>
          </div>
          <p className="text-2xl font-bold text-slate-900">{stats.avgTestScore.toFixed(1)}%</p>
        </div>
      </div>

      {/* Personal Information */}
      <div className="card-gradient max-w-2xl">
        <div className="flex justify-between items-center mb-6">
          <h2 className="text-xl font-semibold text-slate-900 flex items-center gap-2">
            <User size={24} className="text-blue-600"/>
            Personal Information
          </h2>
          {editing && (
            <div className="flex gap-2">
              <button onClick={handleSave} className="btn-primary flex items-center gap-2">
                <Check size={18}/> Save
              </button>
              <button onClick={() => setEditing(false)} className="btn-secondary flex items-center gap-2">
                <X size={18}/> Cancel
              </button>
            </div>
          )}
        </div>

        <div className="space-y-4">
          {editing ? (
            <>
              <div>
                <label className="text-sm font-medium text-slate-700 mb-2 block">First Name</label>
                <input 
                  value={formData.firstName} 
                  onChange={e => setFormData({...formData, firstName: e.target.value})} 
                  className="input-field"
                />
              </div>
              <div>
                <label className="text-sm font-medium text-slate-700 mb-2 block">Last Name</label>
                <input 
                  value={formData.lastName} 
                  onChange={e => setFormData({...formData, lastName: e.target.value})} 
                  className="input-field"
                />
              </div>
              <div>
                <label className="text-sm font-medium text-slate-700 mb-2 block">Phone</label>
                <input 
                  value={formData.phone || ''} 
                  onChange={e => setFormData({...formData, phone: e.target.value})} 
                  className="input-field"
                />
              </div>
              <div>
                <label className="text-sm font-medium text-slate-700 mb-2 block">LinkedIn URL</label>
                <input 
                  value={formData.linkedinUrl || ''} 
                  onChange={e => setFormData({...formData, linkedinUrl: e.target.value})} 
                  className="input-field"
                  placeholder="https://linkedin.com/in/yourprofile"
                />
              </div>
              <div>
                <label className="text-sm font-medium text-slate-700 mb-2 block">GitHub URL</label>
                <input 
                  value={formData.githubUrl || ''} 
                  onChange={e => setFormData({...formData, githubUrl: e.target.value})} 
                  className="input-field"
                  placeholder="https://github.com/yourusername"
                />
              </div>
              <div>
                <label className="text-sm font-medium text-slate-700 mb-2 block">Years of Experience</label>
                <input 
                  type="number" 
                  value={formData.yearsOfExperience || 0} 
                  onChange={e => setFormData({...formData, yearsOfExperience: parseInt(e.target.value) || 0})} 
                  className="input-field"
                  min="0"
                />
              </div>
            </>
          ) : (
            <>
              <div className="flex items-center gap-4 p-4 bg-slate-50 rounded-xl">
                <div className="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
                  <User size={24} className="text-blue-600"/>
                </div>
                <div className="flex-1">
                  <p className="text-sm text-slate-600 font-medium">Full Name</p>
                  <p className="font-semibold text-slate-900">{profile.firstName} {profile.lastName}</p>
                </div>
              </div>
              <div className="flex items-center gap-4 p-4 bg-slate-50 rounded-xl">
                <div className="w-12 h-12 bg-emerald-100 rounded-lg flex items-center justify-center">
                  <Phone size={24} className="text-emerald-600"/>
                </div>
                <div className="flex-1">
                  <p className="text-sm text-slate-600 font-medium">Phone</p>
                  <p className="font-semibold text-slate-900">{profile.phone || 'Not provided'}</p>
                </div>
              </div>
              <div className="flex items-center gap-4 p-4 bg-slate-50 rounded-xl">
                <div className="w-12 h-12 bg-violet-100 rounded-lg flex items-center justify-center">
                  <Globe size={24} className="text-violet-600"/>
                </div>
                <div className="flex-1">
                  <p className="text-sm text-slate-600 font-medium">Years of Experience</p>
                  <p className="font-semibold text-slate-900">{profile.yearsOfExperience} years</p>
                </div>
              </div>
              {profile.linkedinUrl && (
                <div className="flex items-center gap-4 p-4 bg-slate-50 rounded-xl">
                  <div className="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
                    <Linkedin size={24} className="text-blue-600"/>
                  </div>
                  <div className="flex-1">
                    <p className="text-sm text-slate-600 font-medium">LinkedIn</p>
                    <a href={profile.linkedinUrl} target="_blank" rel="noopener noreferrer" className="font-semibold text-blue-600 hover:text-blue-700">
                      {profile.linkedinUrl}
                    </a>
                  </div>
                </div>
              )}
              {profile.githubUrl && (
                <div className="flex items-center gap-4 p-4 bg-slate-50 rounded-xl">
                  <div className="w-12 h-12 bg-slate-800 rounded-lg flex items-center justify-center">
                    <Github size={24} className="text-white"/>
                  </div>
                  <div className="flex-1">
                    <p className="text-sm text-slate-600 font-medium">GitHub</p>
                    <a href={profile.githubUrl} target="_blank" rel="noopener noreferrer" className="font-semibold text-slate-900 hover:text-blue-600">
                      {profile.githubUrl}
                    </a>
                  </div>
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  )
}
export default Profile
