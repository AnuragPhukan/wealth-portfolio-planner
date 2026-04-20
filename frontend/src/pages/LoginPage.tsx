import { FormEvent, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { Button } from '../components/ui/Button';
import { TextField } from '../components/ui/TextField';

export function LoginPage() {
  const { login, error, clearError } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('demo.user@example.com');
  const [password, setPassword] = useState('ChangeMe123!');
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    clearError();
    setIsSubmitting(true);
    try {
      await login({ email, password });
      navigate('/dashboard');
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <main className="auth-screen">
      <section className="auth-panel">
        <Link className="brand-lockup auth-brand" to="/">
          <div className="brand-mark">PW</div>
          <div>
            <strong>Personal Wealth</strong>
            <span>Portfolio Planner</span>
          </div>
        </Link>
        <div className="auth-heading">
          <span className="eyebrow">Secure access</span>
          <h1>Log in</h1>
          <p>Use your account credentials to open the wealth workspace.</p>
        </div>

        <form className="form-stack" onSubmit={handleSubmit}>
          <TextField
            label="Email"
            name="email"
            type="email"
            autoComplete="email"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            required
          />
          <TextField
            label="Password"
            name="password"
            type="password"
            autoComplete="current-password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            required
          />
          {error ? <div className="form-alert">{error}</div> : null}
          <Button fullWidth type="submit" disabled={isSubmitting}>
            {isSubmitting ? 'Signing in...' : 'Sign in'}
          </Button>
        </form>

        <p className="auth-switch">
          New to the planner? <Link to="/register">Create an account</Link>
        </p>
      </section>
    </main>
  );
}
