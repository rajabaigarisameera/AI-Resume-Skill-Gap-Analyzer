import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'
import { Upload, FileText, AlertCircle, CheckCircle, ArrowRight } from 'lucide-react'

const Home = () => {
  const navigate = useNavigate()
  const [file, setFile] = useState(null)
  const [jobDescription, setJobDescription] = useState('')
  const [jobTitle, setJobTitle] = useState('')
  const [companyName, setCompanyName] = useState('')
  const [requiredSkills, setRequiredSkills] = useState('')
  const [loading, setLoading] = useState(false)
  const [uploadResult, setUploadResult] = useState(null)
  const [analysisResult, setAnalysisResult] = useState(null)
  const [error, setError] = useState('')

  const handleFileChange = (e) => {
    const selectedFile = e.target.files[0]
    if (selectedFile) {
      if (selectedFile.size > 10 * 1024 * 1024) {
        setError('File size must be less than 10MB')
        return
      }
      setFile(selectedFile)
      setError('')
    }
  }

  const handleUpload = async () => {
    if (!file) {
      setError('Please select a file')
      return
    }

    setLoading(true)
    setError('')

    const formData = new FormData()
    formData.append('file', file)

    try {
      const response = await api.post('/api/resumes/upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      setUploadResult(response.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to upload resume')
    } finally {
      setLoading(false)
    }
  }

  const handleAnalyze = async () => {
    if (!uploadResult) {
      setError('Please upload a resume first')
      return
    }

    if (!jobTitle || !jobDescription) {
      setError('Please provide job title and description')
      return
    }

    if (!requiredSkills) {
      setError('Please provide required skills')
      return
    }

    setLoading(true)
    setError('')

    try {
      const response = await api.post('/api/analysis/analyze', {
        resumeId: uploadResult.resumeId,
        jobTitle,
        companyName,
        description: jobDescription,
        requiredSkills,
        requiredExperience: null,
        salaryRange: '',
        location: '',
        jobType: ''
      })
      setAnalysisResult(response.data)
      navigate(`/dashboard/${response.data.analysisId}`)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to analyze resume')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-6xl mx-auto">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900 dark:text-white mb-2">
          Analyze Your Resume
        </h1>
        <p className="text-gray-600 dark:text-gray-400">
          Upload your resume and job description to get detailed insights
        </p>
      </div>

      {error && (
        <div className="mb-6 p-4 bg-red-100 border border-red-400 text-red-700 rounded-lg flex items-center">
          <AlertCircle className="mr-2" size={20} />
          {error}
        </div>
      )}

      <div className="grid lg:grid-cols-2 gap-6">
        {/* Resume Upload Section */}
        <div className="card">
          <h2 className="text-xl font-semibold text-gray-900 dark:text-white mb-4 flex items-center">
            <FileText className="mr-2" size={24} />
            Upload Resume
          </h2>

          <div className="border-2 border-dashed border-gray-300 dark:border-gray-600 rounded-lg p-8 text-center hover:border-primary-500 transition-colors">
            <input
              type="file"
              id="resume-upload"
              accept=".pdf,.docx"
              onChange={handleFileChange}
              className="hidden"
            />
            <label
              htmlFor="resume-upload"
              className="cursor-pointer flex flex-col items-center"
            >
              <Upload className="text-gray-400 mb-4" size={48} />
              <p className="text-gray-600 dark:text-gray-400 mb-2">
                {file ? file.name : 'Click to upload or drag and drop'}
              </p>
              <p className="text-sm text-gray-500 dark:text-gray-500">
                PDF or DOCX (max 10MB)
              </p>
            </label>
          </div>

          {file && (
            <button
              onClick={handleUpload}
              disabled={loading}
              className="w-full mt-4 btn-primary disabled:opacity-50"
            >
              {loading ? 'Uploading...' : 'Upload Resume'}
            </button>
          )}

          {uploadResult && (
            <div className="mt-4 p-4 bg-green-100 border border-green-400 text-green-700 rounded-lg flex items-center">
              <CheckCircle className="mr-2" size={20} />
              Resume uploaded successfully!
            </div>
          )}

          {uploadResult && uploadResult.skills && (
            <div className="mt-4">
              <h3 className="font-medium text-gray-900 dark:text-white mb-2">Extracted Skills:</h3>
              <div className="flex flex-wrap gap-2">
                {uploadResult.skills.map((skill, index) => (
                  <span
                    key={index}
                    className="px-3 py-1 bg-primary-100 text-primary-700 rounded-full text-sm"
                  >
                    {skill}
                  </span>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Job Description Section */}
        <div className="card">
          <h2 className="text-xl font-semibold text-gray-900 dark:text-white mb-4 flex items-center">
            <FileText className="mr-2" size={24} />
            Job Description
          </h2>

          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Job Title *
              </label>
              <input
                type="text"
                value={jobTitle}
                onChange={(e) => setJobTitle(e.target.value)}
                className="input-field"
                placeholder="Software Engineer"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Company Name
              </label>
              <input
                type="text"
                value={companyName}
                onChange={(e) => setCompanyName(e.target.value)}
                className="input-field"
                placeholder="Acme Corp"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Required Skills (comma-separated)
              </label>
              <input
                type="text"
                value={requiredSkills}
                onChange={(e) => setRequiredSkills(e.target.value)}
                className="input-field"
                placeholder="Java, Python, React, SQL"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Job Description *
              </label>
              <textarea
                value={jobDescription}
                onChange={(e) => setJobDescription(e.target.value)}
                className="input-field h-48 resize-none"
                placeholder="Paste the full job description here..."
              />
            </div>

            <button
              onClick={handleAnalyze}
              disabled={loading || !uploadResult}
              className="w-full btn-primary disabled:opacity-50 flex items-center justify-center"
            >
              {loading ? 'Analyzing...' : (
                <>
                  Analyze Resume
                  <ArrowRight className="ml-2" size={20} />
                </>
              )}
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}

export default Home
