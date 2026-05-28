import React, { useEffect, useState } from 'react';
import { settingsService } from '../services/api';
import { LoadingSpinner, Toast } from '../components/Common';

export const Settings = () => {
  const [profile, setProfile] = useState(null);
  const [accounts, setAccounts] = useState([]);
  const [accountPage, setAccountPage] = useState(null);
  const [page, setPage] = useState(0);
  const [isLoading, setIsLoading] = useState(false);
  const [isAccountsLoading, setIsAccountsLoading] = useState(false);
  const [toast, setToast] = useState(null);
  const [profileForm, setProfileForm] = useState({ firstName: '', lastName: '', bio: '', phoneNumber: '' });
  const [accountForm, setAccountForm] = useState({ pinterestUserId: '', username: '', accessToken: '', refreshToken: '', boardId: '', boardName: '' });

  useEffect(() => {
    loadProfile();
  }, []);

  useEffect(() => {
    loadAccounts();
  }, [page]);

  const loadProfile = async () => {
    setIsLoading(true);
    try {
      const response = await settingsService.getProfile();
      setProfile(response.data);
      setProfileForm({
        firstName: response.data.firstName || '',
        lastName: response.data.lastName || '',
        bio: response.data.bio || '',
        phoneNumber: response.data.phoneNumber || '',
      });
    } catch (error) {
      console.error(error);
    } finally {
      setIsLoading(false);
    }
  };

  const loadAccounts = async () => {
    setIsAccountsLoading(true);
    try {
      const response = await settingsService.getPinterestAccounts(page, 20);
      setAccounts(response.data.content || []);
      setAccountPage(response.data);
    } catch (error) {
      console.error(error);
    } finally {
      setIsAccountsLoading(false);
    }
  };

  const handleProfileChange = (e) => {
    const { name, value } = e.target;
    setProfileForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleProfileSubmit = async (e) => {
    e.preventDefault();
    setIsLoading(true);
    try {
      const response = await settingsService.updateProfile(profileForm);
      setProfile(response.data);
      setToast({ type: 'success', message: 'Profile updated successfully' });
    } catch (error) {
      setToast({ type: 'error', message: error.response?.data?.message || 'Unable to update profile' });
    } finally {
      setIsLoading(false);
    }
  };

  const handleAccountChange = (e) => {
    const { name, value } = e.target;
    setAccountForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleAddAccount = async (e) => {
    e.preventDefault();
    try {
      await settingsService.addPinterestAccount(accountForm);
      setToast({ type: 'success', message: 'Pinterest account added' });
      setAccountForm({ pinterestUserId: '', username: '', accessToken: '', refreshToken: '', boardId: '', boardName: '' });
      loadAccounts();
    } catch (error) {
      setToast({ type: 'error', message: error.response?.data?.message || 'Failed to add account' });
    }
  };

  const handleDeactivate = async (id) => {
    try {
      await settingsService.deactivatePinterestAccount(id);
      setToast({ type: 'success', message: 'Account deactivated' });
      loadAccounts();
    } catch (error) {
      setToast({ type: 'error', message: 'Unable to deactivate account' });
    }
  };

  return (
    <div className="p-8 max-w-6xl mx-auto space-y-8">
      <h1 className="text-3xl font-bold">Settings</h1>

      <div className="grid gap-6 lg:grid-cols-2">
        <section className="card">
          <h2 className="text-xl font-semibold mb-4">Profile</h2>
          {isLoading && !profile ? (
            <LoadingSpinner />
          ) : (
            <form onSubmit={handleProfileSubmit} className="space-y-4">
              <div>
                <label className="block text-sm font-medium mb-2">First Name</label>
                <input name="firstName" value={profileForm.firstName} onChange={handleProfileChange} className="input" />
              </div>
              <div>
                <label className="block text-sm font-medium mb-2">Last Name</label>
                <input name="lastName" value={profileForm.lastName} onChange={handleProfileChange} className="input" />
              </div>
              <div>
                <label className="block text-sm font-medium mb-2">Phone Number</label>
                <input name="phoneNumber" value={profileForm.phoneNumber} onChange={handleProfileChange} className="input" />
              </div>
              <div>
                <label className="block text-sm font-medium mb-2">Bio</label>
                <textarea name="bio" value={profileForm.bio} onChange={handleProfileChange} className="input h-24 resize-none" />
              </div>
              <button type="submit" className="btn-primary" disabled={isLoading}>
                {isLoading ? <LoadingSpinner size="sm" /> : 'Update Profile'}
              </button>
            </form>
          )}
        </section>

        <section className="card">
          <h2 className="text-xl font-semibold mb-4">Pinterest Accounts</h2>
          <form onSubmit={handleAddAccount} className="space-y-4 mb-6">
            <div>
              <label className="block text-sm font-medium mb-2">Pinterest User ID</label>
              <input name="pinterestUserId" value={accountForm.pinterestUserId} onChange={handleAccountChange} className="input" required />
            </div>
            <div>
              <label className="block text-sm font-medium mb-2">Username</label>
              <input name="username" value={accountForm.username} onChange={handleAccountChange} className="input" required />
            </div>
            <div>
              <label className="block text-sm font-medium mb-2">Board ID</label>
              <input name="boardId" value={accountForm.boardId} onChange={handleAccountChange} className="input" required />
            </div>
            <div>
              <label className="block text-sm font-medium mb-2">Board Name</label>
              <input name="boardName" value={accountForm.boardName} onChange={handleAccountChange} className="input" required />
            </div>
            <div>
              <label className="block text-sm font-medium mb-2">Access Token</label>
              <input name="accessToken" value={accountForm.accessToken} onChange={handleAccountChange} className="input" required />
            </div>
            <div>
              <label className="block text-sm font-medium mb-2">Refresh Token</label>
              <input name="refreshToken" value={accountForm.refreshToken} onChange={handleAccountChange} className="input" required />
            </div>
            <button type="submit" className="btn-primary">Connect Account</button>
          </form>

          <div className="space-y-3">
            {isAccountsLoading ? (
              <LoadingSpinner />
            ) : accounts.length === 0 ? (
              <p className="text-[--text-secondary]">No Pinterest accounts connected yet.</p>
            ) : (
              accounts.map((account) => (
                <div key={account.id} className="p-4 border rounded-lg">
                  <div className="flex justify-between items-start gap-4">
                    <div>
                      <p className="font-semibold">{account.username}</p>
                      <p className="text-sm text-[--text-secondary]">Board: {account.boardName}</p>
                      <p className="text-sm text-[--text-secondary]">Status: {account.isActive ? 'Active' : 'Inactive'}</p>
                      <p className="text-sm text-[--text-secondary]">Expires: {new Date(account.tokenExpiresAt).toLocaleDateString()}</p>
                    </div>
                    <button onClick={() => handleDeactivate(account.id)} className="btn-danger text-sm">
                      Deactivate
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>

          {accountPage && (
            <div className="mt-4 flex items-center justify-between text-sm text-[--text-secondary]">
              <span>
                Page {accountPage.number + 1} of {accountPage.totalPages}
              </span>
              <div className="flex gap-2">
                <button
                  type="button"
                  onClick={() => setPage((currentPage) => Math.max(currentPage - 1, 0))}
                  disabled={accountPage.first || isAccountsLoading}
                  className="btn-secondary"
                >
                  Previous
                </button>
                <button
                  type="button"
                  onClick={() => setPage((currentPage) => Math.min(currentPage + 1, accountPage.totalPages - 1))}
                  disabled={accountPage.last || isAccountsLoading}
                  className="btn-secondary"
                >
                  Next
                </button>
              </div>
            </div>
          )}
        </section>
      </div>

      {toast && <Toast {...toast} onClose={() => setToast(null)} />}
    </div>
  );
};
