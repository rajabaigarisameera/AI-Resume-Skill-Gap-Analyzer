import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'
import { Clock, CheckCircle, XCircle, ArrowRight, ArrowLeft } from 'lucide-react'

const TestTaking = ({ questions, category, skillTopic, difficulty, onExit }) => {
  const navigate = useNavigate()
  const [currentQuestion, setCurrentQuestion] = useState(0)
  const [answers, setAnswers] = useState({})
  const [timeElapsed, setTimeElapsed] = useState(0)
  const [submitted, setSubmitted] = useState(false)
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(false)

  // Timer
  useState(() => {
    const timer = setInterval(() => {
      if (!submitted) setTimeElapsed(prev => prev + 1)
    }, 1000)
    return () => clearInterval(timer)
  }, [submitted])

  const handleAnswerSelect = (questionId, answer) => {
    setAnswers(prev => ({ ...prev, [questionId]: answer }))
  }

  const handleNext = () => {
    if (currentQuestion < questions.length - 1) {
      setCurrentQuestion(prev => prev + 1)
    }
  }

  const handlePrevious = () => {
    if (currentQuestion > 0) {
      setCurrentQuestion(prev => prev - 1)
    }
  }

  const handleSubmit = async () => {
    setLoading(true)
    
    // Convert answers to Map<Long, String> format expected by backend
    const answersMap = {}
    questions.forEach(q => {
      if (q.id) {
        answersMap[q.id] = answers[q.id] || null
      }
    })

    const submission = {
      skillTopic: skillTopic || 'General',
      answers: answersMap
    }

    try {
      const res = await api.post('/api/interview/submit', submission)
      setResult(res.data)
      setSubmitted(true)
    } catch (err) {
      console.error('Submit error:', err)
      if (err.response?.status === 401) {
        alert('Please login to submit the test')
      } else {
        alert('Failed to submit test. Please try again.')
      }
    } finally {
      setLoading(false)
    }
  }

  const formatTime = (seconds) => {
    const mins = Math.floor(seconds / 60)
    const secs = seconds % 60
    return `${mins}:${secs.toString().padStart(2, '0')}`
  }

  if (submitted && result) {
    return (
      <div className="max-w-4xl mx-auto">
        <div className="card mb-6 text-center">
          <h1 className="text-3xl font-bold mb-4">Test Results</h1>
          <div className="grid grid-cols-3 gap-4 mb-6">
            <div className="p-4 bg-green-50 rounded">
              <p className="text-3xl font-bold text-green-600">{result.correctAnswers}</p>
              <p className="text-sm text-gray-600">Correct</p>
            </div>
            <div className="p-4 bg-red-50 rounded">
              <p className="text-3xl font-bold text-red-600">{result.totalQuestions - result.correctAnswers}</p>
              <p className="text-sm text-gray-600">Wrong</p>
            </div>
            <div className="p-4 bg-blue-50 rounded">
              <p className="text-3xl font-bold text-blue-600">{result.score?.toFixed(1)}%</p>
              <p className="text-sm text-gray-600">Score</p>
            </div>
          </div>
          <button onClick={onExit} className="btn-primary">
            Back to Interview Preparation
          </button>
        </div>

        <div className="card">
          <h2 className="text-xl font-semibold mb-4">Detailed Review</h2>
          <div className="space-y-4">
            {questions.map((q, i) => {
              const userAnswer = answers[q.id]
              const isCorrect = userAnswer === q.correctAnswer

              return (
                <div key={q.id} className={`p-4 rounded border ${isCorrect ? 'border-green-300 bg-green-50' : 'border-red-300 bg-red-50'}`}>
                  <div className="flex items-start mb-2">
                    {isCorrect ? (
                      <CheckCircle className="text-green-600 mr-2 mt-1" size={20} />
                    ) : (
                      <XCircle className="text-red-600 mr-2 mt-1" size={20} />
                    )}
                    <div className="flex-1">
                      <p className="font-medium mb-2">Q{i+1}: {q.questionText}</p>
                      {q.options && q.options.length > 0 && (
                        <div className="space-y-1 mb-2">
                          {q.options.map((opt, j) => (
                            <div
                              key={j}
                              className={`p-2 rounded border ${
                                opt === q.correctAnswer ? 'border-green-500 bg-green-100' :
                                opt === userAnswer && opt !== q.correctAnswer ? 'border-red-500 bg-red-100' :
                                'border-gray-200'
                              }`}
                            >
                              {String.fromCharCode(65 + j)}. {opt}
                              {opt === q.correctAnswer && <span className="ml-2 text-green-600 font-medium">(Correct)</span>}
                              {opt === userAnswer && opt !== q.correctAnswer && <span className="ml-2 text-red-600 font-medium">(Your Answer)</span>}
                            </div>
                          ))}
                        </div>
                      )}
                      {q.explanation && (
                        <p className="text-sm text-gray-600 p-2 bg-white rounded mt-2">
                          <strong>Explanation:</strong> {q.explanation}
                        </p>
                      )}
                    </div>
                  </div>
                </div>
              )
            })}
          </div>
        </div>
      </div>
    )
  }

  const question = questions[currentQuestion]
  const progress = ((currentQuestion + 1) / questions.length) * 100

  return (
    <div className="max-w-4xl mx-auto">
      <div className="card mb-4">
        <div className="flex justify-between items-center mb-4">
          <div>
            <h1 className="text-2xl font-bold">Test: {skillTopic || 'All Topics'}</h1>
            <p className="text-sm text-gray-600">
              Category: {category} | Difficulty: {difficulty || 'All Levels'}
            </p>
          </div>
          <div className="flex items-center text-lg">
            <Clock className="mr-2" size={20} />
            {formatTime(timeElapsed)}
          </div>
        </div>
        <div className="w-full bg-gray-200 rounded-full h-2">
          <div className="bg-primary-600 h-2 rounded-full transition-all" style={{ width: `${progress}%` }}></div>
        </div>
        <p className="text-sm text-gray-600 mt-1">Question {currentQuestion + 1} of {questions.length}</p>
      </div>

      <div className="card mb-4">
        <h2 className="text-xl font-semibold mb-4">{question.questionText}</h2>
        {question.options && question.options.length > 0 && (
          <div className="space-y-2">
            {question.options.map((opt, i) => (
              <button
                key={i}
                onClick={() => handleAnswerSelect(question.id, opt)}
                className={`w-full p-3 text-left rounded border transition-all ${
                  answers[question.id] === opt
                    ? 'border-primary-600 bg-primary-50 text-primary-700'
                    : 'border-gray-200 hover:border-primary-300'
                }`}
              >
                <span className="font-medium mr-2">{String.fromCharCode(65 + i)}.</span>
                {opt}
              </button>
            ))}
          </div>
        )}
        {question.questionType === 'Descriptive' && (
          <textarea
            className="w-full p-3 border rounded"
            rows={4}
            placeholder="Type your answer here..."
            onChange={(e) => handleAnswerSelect(question.id, e.target.value)}
            value={answers[question.id] || ''}
          />
        )}
      </div>

      <div className="flex justify-between">
        <button
          onClick={handlePrevious}
          disabled={currentQuestion === 0}
          className="btn-secondary flex items-center"
        >
          <ArrowLeft className="mr-2" size={20} /> Previous
        </button>
        {currentQuestion === questions.length - 1 ? (
          <button
            onClick={handleSubmit}
            disabled={loading}
            className="btn-primary"
          >
            {loading ? 'Submitting...' : 'Submit Test'}
          </button>
        ) : (
          <button
            onClick={handleNext}
            className="btn-primary flex items-center"
          >
            Next <ArrowRight className="ml-2" size={20} />
          </button>
        )}
      </div>
    </div>
  )
}

export default TestTaking
