import React, { useEffect, useState } from 'react';
import { promptService } from '../services/api';
import { LoadingSpinner, Toast } from '../components/Common';

const promptTypes = [
  'TITLE_GENERATION',
  'DESCRIPTION_GENERATION',
  'HASHTAG_GENERATION',
  'IMAGE_PROMPT_GENERATION',
  'SEO_KEYWORD_GENERATION',
  'VIRALITY_SCORING',
];

export const PromptTemplates = () => {
  const [templates, setTemplates] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [toast, setToast] = useState(null);
  const [form, setForm] = useState({ name: '', promptType: 'TITLE_GENERATION', template: '', description: '' });
  const [editTemplateId, setEditTemplateId] = useState(null);

  useEffect(() => {
    loadTemplates();
  }, []);

  const loadTemplates = async () => {
    setIsLoading(true);
    try {
      const response = await promptService.getPromptTemplates();
      setTemplates(response.data || []);
    } catch (error) {
      console.error(error);
    } finally {
      setIsLoading(false);
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (editTemplateId) {
      try {
        const response = await promptService.updatePromptTemplate(editTemplateId, {
          name: form.name,
          promptType: form.promptType,
          template: form.template,
          description: form.description,
        });
        setToast({ type: 'success', message: 'Template updated' });
        updateTemplateInList(response.data);
        setEditTemplateId(null);
      } catch (err) {
        setToast({ type: 'error', message: 'Update failed' });
      }
    } else {
      try {
        const response = await promptService.createPromptTemplate(form);
        setToast({ type: 'success', message: 'Template created' });
        setTemplates((prev) => [response.data, ...prev]);
      } catch (err) {
        setToast({ type: 'error', message: 'Creation failed' });
      }
    }
    setForm({ name: '', promptType: 'TITLE_GENERATION', template: '', description: '' });
  };

  const handleCancelEdit = () => {
    setEditTemplateId(null);
    setForm({ name: '', promptType: 'TITLE_GENERATION', template: '', description: '' });
  };

  const updateTemplateInList = (updated) => {
    setTemplates((prev) => prev.map((item) => (item.id === updated.id ? updated : item)));
  };

  const handleEdit = (item) => {
    setEditTemplateId(item.id);
    setForm({
      name: item.name,
      promptType: item.promptType,
      template: item.template,
      description: item.description || '',
    });
  };

  const handleDeactivate = async (id) => {
    try {
      await promptService.deactivatePromptTemplate(id);
      setTemplates((prev) => prev.filter((item) => item.id !== id));
      setToast({ type: 'success', message: 'Prompt template deactivated' });
    } catch (err) {
      setToast({ type: 'error', message: 'Could not deactivate template' });
    }
  };

  return (
    <div className="p-8 max-w-6xl mx-auto space-y-8">
      <h1 className="text-3xl font-bold">Prompt Templates</h1>

      <div className="grid gap-6 lg:grid-cols-2">
        <section className="card">
          <h2 className="text-xl font-semibold mb-4">{editTemplateId ? 'Edit Template' : 'New Template'}</h2>
          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="block text-sm font-medium mb-2">Name</label>
              <input name="name" value={form.name} onChange={handleChange} className="input" required />
            </div>
            <div>
              <label className="block text-sm font-medium mb-2">Prompt Type</label>
              <select name="promptType" value={form.promptType} onChange={handleChange} className="input" required>
                {promptTypes.map((type) => (
                  <option key={type} value={type}>{type.replace('_', ' ')}</option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium mb-2">Template</label>
              <textarea name="template" value={form.template} onChange={handleChange} className="input h-28 resize-none" required />
            </div>
            <div>
              <label className="block text-sm font-medium mb-2">Description</label>
              <textarea name="description" value={form.description} onChange={handleChange} className="input h-20 resize-none" />
            </div>
            <div className="flex gap-3 items-center">
              <button type="submit" className="btn-primary">
                {editTemplateId ? 'Save Changes' : 'Create Template'}
              </button>
              {editTemplateId && (
                <button type="button" onClick={handleCancelEdit} className="btn-secondary">
                  Cancel
                </button>
              )}
            </div>
          </form>
        </section>

        <section className="card">
          <h2 className="text-xl font-semibold mb-4">Active Templates</h2>
          {isLoading ? (
            <LoadingSpinner />
          ) : templates.length === 0 ? (
            <p className="text-[--text-secondary]">No prompt templates available yet.</p>
          ) : (
            <div className="space-y-3">
              {templates.map((item) => (
                <div key={item.id} className="p-4 border rounded-lg">
                  <div className="flex justify-between items-start gap-3">
                    <div>
                      <p className="font-semibold">{item.name}</p>
                      <p className="text-sm text-[--text-secondary]">{item.promptType}</p>
                    </div>
                    <div className="flex gap-2">
                      <button type="button" onClick={() => handleEdit(item)} className="btn-secondary text-sm">
                        Edit
                      </button>
                      <button type="button" onClick={() => handleDeactivate(item.id)} className="btn-danger text-sm">
                        Deactivate
                      </button>
                    </div>
                  </div>
                  <p className="mt-3 text-sm">{item.description || 'No description provided.'}</p>
                </div>
              ))}
            </div>
          )}
        </section>
      </div>

      {toast && <Toast {...toast} onClose={() => setToast(null)} />}
    </div>
  );
};
