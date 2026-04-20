import { FormEvent, useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { Button } from '../components/ui/Button';
import { TextField } from '../components/ui/TextField';

export function RegisterPage() {
  const { register, error, clearError } = useAuth();
  const navigate = useNavigate();
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  const passwordHint = useMemo(() => {
    if (!password) {
      return 'Minimum 10 characters';
    }
    return password.length >= 10 ? 'Password length accepted' : `${10 - password.length} more characters required`;
  }, [password]);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    clearError();
    setIsSubmitting(true);
    try {
      await register({ firstName, lastName, email, password });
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
          <span className="eyebrow">Account setup</span>
          <h1>Create account</h1>
          <p>Registration creates a secured profile and signs you in with a JWT access token.</p>
        </div>

        <form className="form-stack" onSubmit={handleSubmit}>
          <div className="two-column-fields">
            <TextField
              label="First name"
              name="firstName"
              autoComplete="given-name"
              value={firstName}
              onChange={(event) => setFirstName(event.target.value)}
              required
            />
            <TextField
              label="Last name"
              name="lastName"
              autoComplete="family-name"
              value={lastName}
              onChange={(event) => setLastName(event.target.value)}
              required
            />
          </div>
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
            autoComplete="new-password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            helperText={passwordHint}
            minLength={10}
            required
          />
          {error ? <div className="form-alert">{error}</div> : null}
          <Button fullWidth type="submit" disabled={isSubmitting || password.length < 10}>
            {isSubmitting ? 'Creating account...' : 'Create account'}
          </Button>
        </form>

        <p className="auth-switch">
          Already registered? <Link to="/login">Log in</Link>
        </p>
      </section>
    </main>
  );
}
