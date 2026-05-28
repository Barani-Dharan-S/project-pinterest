import React, { useState } from 'react';
import { contentService } from '../services/api';
import { useContentStore } from '../store/index';
import { Toast, LoadingSpinner } from '../components/Common';

export const ContentGenerator = () => {
  const [formData, setFormData] = useState({
    niche: '',
    topic: '',
    style: '',
    targetAudience: '',
    generateImagePrompt: true,
    generateSEOKeywords: true,
    scoreVirality: true,
  });
  const [generatedContent, setGeneratedContent] = useState(null);
  const [toast, setToast] = useState(null);
  const [isLoading, setIsLoading] = useState(false);
  const { addContent } = useContentStore();

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsLoading(true);
    try {
      const response = await contentService.generateContent(formData);
      setGeneratedContent(response.data);
      addContent(response.data);
      setToast({ type: 'success', message: 'Content generated successfully!' });
    } catch (error) {
      setToast({ type: 'error', message: 'Failed to generate content' });
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="p-8 max-w-6xl mx-auto">
      <h1 className="text-3xl font-bold mb-8">AI Content Generator</h1>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        {/* Form */}
        <div className="card">
          <h2 className="text-xl font-bold mb-6">Generate Content</h2>
          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="block text-sm font-medium mb-2">Niche *</label>
              <input
                type="text"
                name="niche"
                value={formData.niche}
                onChange={handleChange}
                className="input"
                placeholder="e.g., home-decor, fashion, fitness"
                required
              />
            </div>

            <div>
              <label className="block text-sm font-medium mb-2">Topic *</label>
              <input
                type="text"
                name="topic"
                value={formData.topic}
                onChange={handleChange}
                className="input"
                placeholder="e.g., minimalist-bedroom-design"
                required
              />
            </div>

            <div>
              <label className="block text-sm font-medium mb-2">Style</label>
              <input
                type="text"
                name="style"
                value={formData.style}
                onChange={handleChange}
                className="input"
                placeholder="e.g., modern, vintage, bohemian"
              />
            </div>

            <div>
              <label className="block text-sm font-medium mb-2">Target Audience</label>
              <input
                type="text"
                name="targetAudience"
                value={formData.targetAudience}
                onChange={handleChange}
                className="input"
                placeholder="e.g., millennials, parents, professionals"
              />
            </div>

            <div className="space-y-2 pt-4">
              <label className="flex items-center">
                <input
                  type="checkbox"
                  name="generateImagePrompt"
                  checked={formData.generateImagePrompt}
                  onChange={handleChange}
                  className="mr-2"
                />
                <span className="text-sm">Generate Image Prompt</span>
              </label>
              <label className="flex items-center">
                <input
                  type="checkbox"
                  name="generateSEOKeywords"
                  checked={formData.generateSEOKeywords}
                  onChange={handleChange}
                  className="mr-2"
                />
                <span className="text-sm">Generate SEO Keywords</span>
              </label>
              <label className="flex items-center">
                <input
                  type="checkbox"
                  name="scoreVirality"
                  checked={formData.scoreVirality}
                  onChange={handleChange}
                  className="mr-2"
                />
                <span className="text-sm">Score Virality</span>
              </label>
            </div>

            <button
              type="submit"
              className="btn-primary w-full mt-6"
              disabled={isLoading}
            >
              {isLoading ? <LoadingSpinner size="sm" /> : 'Generate Content'}
            </button>
          </form>
        </div>

        {/* Generated Content Preview */}
        {generatedContent && (
          <div className="card">
            <h2 className="text-xl font-bold mb-4">Generated Content</h2>
            <div className="space-y-4">
              <div>
                <p className="text-[--text-secondary] text-xs uppercase">Title</p>
                <p className="text-lg font-semibold">{generatedContent.title}</p>
              </div>

              <div>
                <p className="text-[--text-secondary] text-xs uppercase">Description</p>
                <p className="text-sm">{generatedContent.description}</p>
              </div>

              {generatedContent.imagePrompt && (
                <div>
                  <p className="text-[--text-secondary] text-xs uppercase">Image Prompt</p>
                  <p className="text-sm">{generatedContent.imagePrompt}</p>
                </div>
              )}

              {generatedContent.hashtags && (
                <div>
                  <p className="text-[--text-secondary] text-xs uppercase">Hashtags</p>
                  <p className="text-sm">{generatedContent.hashtags}</p>
                </div>
              )}

              {generatedContent.viralityScore && (
                <div>
                  <p className="text-[--text-secondary] text-xs uppercase">Virality Score</p>
                  <div className="flex items-center gap-2">
                    <div className="flex-1 bg-[--bg-tertiary] rounded-full h-2">
                      <div
                        className="bg-gradient-to-r from-orange-500 to-red-500 h-2 rounded-full"
                        style={{ width: `${generatedContent.viralityScore}%` }}
                      />
                    </div>
                    <span className="font-bold">{generatedContent.viralityScore.toFixed(1)}%</span>
                  </div>
                </div>
              )}

              <button className="btn-primary w-full">Schedule Post</button>
            </div>
          </div>
        )}
      </div>

      {toast && <Toast {...toast} onClose={() => setToast(null)} />}
    </div>
  );
};
