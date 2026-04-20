import { FormEvent, useState } from 'react';
import { apiClient, apiErrorMessage } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { UserProfile } from '../auth/types';
import { Button } from '../components/ui/Button';
import { TextField } from '../components/ui/TextField';

export function ProfilePage() {
  const { user, refreshUser } = useAuth();
  const [firstName, setFirstName] = useState(user?.firstName ?? '');
  const [lastName, setLastName] = useState(user?.lastName ?? '');
  const [status, setStatus] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setStatus(null);
    setError(null);
    setIsSubmitting(true);
    try {
      await apiClient.put<UserProfile>('/users/profile', { firstName, lastName });
      await refreshUser();
      setStatus('Profile updated');
    } catch (err) {
      setError(apiErrorMessage(err));
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <section className="settings-layout">
      <div className="settings-copy">
        <span className="eyebrow">Account</span>
        <h2>Profile settings</h2>
        <p>Personal details are stored in PostgreSQL and protected behind JWT authentication.</p>
      </div>

      <form className="settings-form form-stack" onSubmit={handleSubmit}>
        <div className="two-column-fields">
          <TextField
            label="First name"
            name="firstName"
            value={firstName}
            onChange={(event) => setFirstName(event.target.value)}
            required
          />
          <TextField
            label="Last name"
            name="lastName"
            value={lastName}
            onChange={(event) => setLastName(event.target.value)}
            required
          />
        </div>
        <TextField label="Email" name="email" value={user?.email ?? ''} disabled />
        <div className="readonly-grid">
          <div>
            <span>Role</span>
            <strong>{user?.role}</strong>
          </div>
          <div>
            <span>Created</span>
            <strong>{user?.createdAt ? new Date(user.createdAt).toLocaleDateString() : '-'}</strong>
          </div>
        </div>
        {status ? <div className="form-success">{status}</div> : null}
        {error ? <div className="form-alert">{error}</div> : null}
        <Button type="submit" disabled={isSubmitting}>
          {isSubmitting ? 'Saving...' : 'Save changes'}
        </Button>
      </form>
    </section>
  );
}
