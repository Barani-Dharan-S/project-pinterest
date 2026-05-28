import React from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '../store/index';
import { Menu, LogOut, Settings } from 'lucide-react';
import { useState } from 'react';

export const Navbar = () => {
  const { logout, user } = useAuthStore();
  const navigate = useNavigate();
  const [isMenuOpen, setIsMenuOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="glass border-b border-[--border-color] sticky top-0 z-40">
      <div className="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <h1 className="text-2xl font-bold">🎨 PinAuto</h1>
        </div>

        <div className="flex items-center gap-6">
          <button
            onClick={() => setIsMenuOpen(!isMenuOpen)}
            className="md:hidden text-[--text-secondary] hover:text-[--text-primary]"
          >
            <Menu size={24} />
          </button>

          <div className="hidden md:flex items-center gap-6">
            <button onClick={() => navigate('/dashboard')} className="text-[--text-secondary] hover:text-[--text-primary]">
              Dashboard
            </button>
            <button onClick={() => navigate('/generator')} className="text-[--text-secondary] hover:text-[--text-primary]">
              Generator
            </button>
            <button onClick={() => navigate('/scheduler')} className="text-[--text-secondary] hover:text-[--text-primary]">
              Scheduler
            </button>
            <button onClick={() => navigate('/analytics')} className="text-[--text-secondary] hover:text-[--text-primary]">
              Analytics
            </button>
            <button onClick={() => navigate('/prompts')} className="text-[--text-secondary] hover:text-[--text-primary]">
              Prompts
            </button>
          </div>

          <div className="flex items-center gap-3">
            <button onClick={() => navigate('/settings')} className="p-2 hover:bg-[--bg-tertiary] rounded-lg">
              <Settings size={20} className="text-[--text-secondary]" />
            </button>
            <button onClick={handleLogout} className="p-2 hover:bg-[--bg-tertiary] rounded-lg text-red-500">
              <LogOut size={20} />
            </button>
          </div>
        </div>
      </div>

      {/* Mobile menu */}
      {isMenuOpen && (
        <div className="md:hidden border-t border-[--border-color] p-4 space-y-2">
          <button onClick={() => navigate('/dashboard')} className="w-full text-left p-2 hover:bg-[--bg-tertiary] rounded">
            Dashboard
          </button>
          <button onClick={() => navigate('/generator')} className="w-full text-left p-2 hover:bg-[--bg-tertiary] rounded">
            Generator
          </button>
          <button onClick={() => navigate('/scheduler')} className="w-full text-left p-2 hover:bg-[--bg-tertiary] rounded">
            Scheduler
          </button>
          <button onClick={() => navigate('/analytics')} className="w-full text-left p-2 hover:bg-[--bg-tertiary] rounded">
            Analytics
          </button>
          <button onClick={() => navigate('/prompts')} className="w-full text-left p-2 hover:bg-[--bg-tertiary] rounded">
            Prompts
          </button>
        </div>
      )}
    </nav>
  );
};

export const Sidebar = () => {
  const navigate = useNavigate();

  return (
    <aside className="hidden md:block w-64 bg-[--bg-secondary] border-r border-[--border-color] p-6 fixed left-0 top-0 h-screen overflow-y-auto">
      <h2 className="text-xl font-bold mb-8">Menu</h2>
      <nav className="space-y-2">
        <button onClick={() => navigate('/dashboard')} className="w-full text-left p-3 hover:bg-[--bg-tertiary] rounded-lg">
          Dashboard
        </button>
        <button onClick={() => navigate('/generator')} className="w-full text-left p-3 hover:bg-[--bg-tertiary] rounded-lg">
          Content Generator
        </button>
        <button onClick={() => navigate('/scheduler')} className="w-full text-left p-3 hover:bg-[--bg-tertiary] rounded-lg">
          Scheduler
        </button>
        <button onClick={() => navigate('/analytics')} className="w-full text-left p-3 hover:bg-[--bg-tertiary] rounded-lg">
          Analytics
        </button>
        <button onClick={() => navigate('/prompts')} className="w-full text-left p-3 hover:bg-[--bg-tertiary] rounded-lg">
          Prompt Templates
        </button>
        <button onClick={() => navigate('/settings')} className="w-full text-left p-3 hover:bg-[--bg-tertiary] rounded-lg">
          Settings
        </button>
      </nav>
    </aside>
  );
};

export const MainLayout = ({ children }) => {
  return (
    <div className="min-h-screen bg-[--bg-primary]">
      <Navbar />
      <div className="flex">
        <Sidebar />
        <main className="flex-1 md:ml-64">
          {children}
        </main>
      </div>
    </div>
  );
};
