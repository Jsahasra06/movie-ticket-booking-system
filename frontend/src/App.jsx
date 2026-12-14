import React, { useEffect, useState } from 'react';
import { Routes, Route, Link, useNavigate, useParams } from 'react-router-dom';
import { api } from './api';
import QRCode from 'qrcode';


//Code for navBar
function Nav({ user, onLogout }) {
  return (
    <nav>
      <Link className="brand" to="/"><span className="brand-mark">C</span><span>CINE<span>VERSE</span></span></Link>
      <div>
        <Link className="nav-link" to="/">Movies</Link>
        {user ? <>
          <Link className="nav-link" to="/history">My bookings</Link>
          <span className="welcome">Hi, {user.name}</span>
          <button className="small secondary" onClick={onLogout}>Logout</button>
        </> : <>
          <Link className="nav-link" to="/login">Sign in</Link>
          <Link className="nav-link nav-register" to="/register">Get started</Link>
        </>}
      </div>
    </nav>
  );
}


//code for Home page
function Home() {
  const [movies, setMovies] = useState([]);
  const [search, setSearch] = useState('');
  const [error, setError] = useState('');

  async function load(q = '') {
    try {
      setMovies(await api('/movies' + (q ? '?search=' + encodeURIComponent(q) : '')));
      setError('');
    } catch (e) { setError(e.message); }
  }

  useEffect(() => { load(); }, []);

  return (
    <main>
      <section className="hero">
        <div className="hero-copy">
          <p className="eyebrow"><span></span> NOW PLAYING</p>
          <h1>Feel every story<br/><em>on the big screen.</em></h1>
          <p className="hero-text">Discover your next favourite movie and reserve the perfect seats.</p>
          <div className="hero-actions">
            <Link className="button hero-button" to={movies[0] ? `/movies/${movies[0].id}` : '#movies'}>Explore movies <span>→</span></Link>
            <span className="hero-rating">★ 4.8 <small>audience rating</small></span>
          </div>
        </div>
      </section>

      <div className="section-head" id="movies">
        <div><p className="eyebrow">CURATED FOR YOU</p><h2>Now showing</h2></div>
        <div className="search-box">
          <span>⌕</span>
          <input placeholder="Search movies or genres" value={search} onChange={e => setSearch(e.target.value)} onKeyDown={e => e.key === 'Enter' && load(search)} />
          <button onClick={() => load(search)}>Search</button>
        </div>
      </div>
      {error && <p className="error">{error}. Ensure the Spring Boot backend and PostgreSQL are running.</p>}
      <div className="movies">
        {movies.map(m => (
          <article className="movie" key={m.id}>
            <Link className="poster-link" to={`/movies/${m.id}`}>
              <img src={m.posterUrl || 'https://placehold.co/400x550/171925/ffffff?text=Movie'} alt={m.title}/>
              <span className="age-rating">UA</span>
            </Link>
            <div className="movie-body">
              <p className="genre">{m.genre}</p>
              <h3>{m.title}</h3>
              <p className="meta">{m.language} · {m.durationMinutes} min</p>
              <Link className="card-link" to={`/movies/${m.id}`}>View shows <span>→</span></Link>
            </div>
          </article>
        ))}
      </div>
    </main>
  );
}

//Code for Auth
function Auth({ mode, setUser }) {
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [error, setError] = useState('');
  const nav = useNavigate();
  const signup = mode === 'register';

  async function submit(e) {
    e.preventDefault();
    setError('');
    try {
      const data = await api('/auth/' + (signup ? 'signup' : 'login'), { method: 'POST', body: JSON.stringify(form) });
      if (!signup) {
        localStorage.setItem('user', JSON.stringify(data));
        setUser(data);
      } else {
        alert('Registration successful. Please log in.');
      }
      nav(signup ? '/login' : '/');
    } catch (e) { setError(e.message); }
  }

  return (
    <main className="auth-page">
      <section className="auth-art">
        <p className="eyebrow">CINEVERSE PREMIERE</p>
        <h1>The best seat<br/>in the house.</h1>
        <p>Sign in to discover shows and keep every booking in one place.</p>
      </section>
      <form className="panel auth-panel" onSubmit={submit}>
        <p className="eyebrow">{signup ? 'JOIN CINEVERSE' : 'WELCOME BACK'}</p>
        <h2>{signup ? 'Create account' : 'Sign in'}</h2>
        {signup && <label>Full name<input required placeholder="Your name" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })}/></label>}
        <label>Email address<input required type="email" placeholder="you@example.com" value={form.email} onChange={e => setForm({ ...form, email: e.target.value })}/></label>
        <label>Password<input required minLength="6" type="password" placeholder="Minimum 6 characters" value={form.password} onChange={e => setForm({ ...form, password: e.target.value })}/></label>
        {error && <p className="error">{error}</p>}
        <button className="auth-submit">{signup ? 'Create account' : 'Sign in'}</button>
        <p className="auth-switch">{signup ? 'Already registered? ' : 'New here? '}<Link to={signup ? '/login' : '/register'}>{signup ? 'Sign in' : 'Create an account'}</Link></p>
      </form>
    </main>
  );
}

function MoviePage({ user }) {
  const { id } = useParams();
  const [movie, setMovie] = useState(null);
  const [shows, setShows] = useState([]);
  const [selectedDate, setSelectedDate] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    api('/movies/' + id).then(setMovie).catch(e => setError(e.message));
    api('/shows/' + id).then(data => {
      setShows(data);
      setSelectedDate(data[0]?.showTime?.slice(0, 10) || '');
    }).catch(e => setError(e.message));
  }, [id]);

  const showDates = [...new Set(shows.map(show => show.showTime.slice(0, 10)))].sort();
  const selectedShows = shows
    .filter(show => show.showTime.startsWith(selectedDate))
    .sort((a, b) => a.showTime.localeCompare(b.showTime));

  return (
    <main>
      {error && <p className="error">{error}</p>}
      {movie && <>
        <div className="detail">
          <div className="detail-poster"><img src={movie.posterUrl} alt={movie.title}/></div>
          <div className="detail-copy">
            <p className="eyebrow">NOW PLAYING</p><h1>{movie.title}</h1>
            <div className="detail-meta"><span>{movie.genre}</span><span>{movie.language}</span><span>{movie.durationMinutes} min</span></div>
            <p className="synopsis">{movie.description}</p>
          </div>
        </div>
        <div className="show-heading"><p className="eyebrow">SELECT YOUR EXPERIENCE</p><h2>Choose date & showtime</h2></div>
        <div className="date-picker" aria-label="Available show dates">
          {showDates.map(date => {
            const dateValue = new Date(`${date}T00:00:00`);
            return <button type="button" key={date} className={`date-option ${selectedDate === date ? 'active' : ''}`} onClick={() => setSelectedDate(date)}>
              <span>{dateValue.toLocaleDateString([], { weekday: 'short' })}</span>
              <strong>{dateValue.toLocaleDateString([], { day: 'numeric' })}</strong>
              <small>{dateValue.toLocaleDateString([], { month: 'short' })}</small>
            </button>;
          })}
        </div>
        <div className="show-list">
          {selectedShows.map(s => (
            <div className="show" key={s.id}>
              <div className="show-theatre"><span className="theatre-icon">●</span><div><b>{s.theatre.name}</b><p>{s.theatre.location}</p></div></div>
              <div className="show-time"><b>{new Date(s.showTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</b><p>{new Date(s.showTime).toLocaleDateString([], { weekday: 'short', day: 'numeric', month: 'short' })}</p></div>
              <p className="show-price">₹{s.ticketPrice}<small> / seat</small></p>
              <Link className="button show-button" to={user ? `/shows/${s.id}/seats` : '/login'}>Select seats</Link>
            </div>
          ))}
        </div>
      </>}
    </main>
  );
}

function SeatsPage({ user }) {
  const { id } = useParams();
  const [seats, setSeats] = useState([]);
  const [selected, setSelected] = useState([]);
  const [show, setShow] = useState(null);
  const [error, setError] = useState('');
  const nav = useNavigate();

  async function load() {
    try {
      const seatData = await api('/seats/' + id);
      setSeats(seatData);
      setShow(seatData[0]?.show || null);
    } catch (e) { setError(e.message); }
  }

  useEffect(() => { load(); }, [id]);
  function toggle(s) { setSelected(old => old.includes(s.id) ? old.filter(x => x !== s.id) : [...old, s.id]); }
  async function book() {
    try {
      const result = await api('/bookings', { method: 'POST', body: JSON.stringify({ userId: user.userId, showId: Number(id), seatIds: selected }) });
      alert(`Booking confirmed! Booking #${result.bookingId}. Total ₹${result.totalAmount}`);
      nav('/history');
    } catch (e) { setError(e.message); load(); }
  }

  const total = show ? show.ticketPrice * selected.length : 0;
  return (
    <main className="seat-page">
      <div className="seat-header">
        <div><p className="eyebrow">CHOOSE YOUR EXPERIENCE</p><h1>Select seats</h1>{show && <p>{show.movie.title} · {show.theatre.name}</p>}</div>
        {show && <div className="show-chip">{new Date(show.showTime).toLocaleDateString([], { weekday: 'short', day: 'numeric', month: 'short' })}<span>{new Date(show.showTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</span></div>}
      </div>
      {error && <p className="error">{error}</p>}
      <div className="cinema-layout">
        <div className="seat-section">
          <div className="screen-curve"><span></span></div><p className="screen-label">SCREEN</p>
          <div className="seat-grid">{seats.map(s => <button key={s.id} disabled={s.booked} aria-label={`Seat ${s.seatNumber}`} className={`seat ${s.booked ? 'booked' : ''} ${selected.includes(s.id) ? 'selected' : ''}`} onClick={() => toggle(s)}>{s.seatNumber}</button>)}</div>
          <div className="legend"><span><i className="available"></i>Available</span><span><i className="chosen"></i>Selected</span><span><i className="occupied"></i>Booked</span></div>
        </div>
        <aside className="booking-card">
          <p className="eyebrow">YOUR SEATS</p><h2>Booking summary</h2>
          <div className="summary-row"><span>Seats</span><b>{selected.length ? selected.map(id => seats.find(s => s.id === id)?.seatNumber).join(', ') : 'None selected'}</b></div>
          <div className="summary-row"><span>Ticket price</span><b>₹{show?.ticketPrice || 0} × {selected.length}</b></div>
          <div className="summary-total"><span>Total</span><strong>₹{total}</strong></div>
          <button className="confirm-button" disabled={!selected.length} onClick={book}>Confirm booking <span>→</span></button>
        </aside>
      </div>
    </main>
  );
}

function History({ user }) {
  const [items, setItems] = useState([]);
  const [qrCodes, setQrCodes] = useState({});
  const [error, setError] = useState('');
  useEffect(() => { api('/bookings/user/' + user.userId).then(setItems).catch(e => setError(e.message)); }, []);

  useEffect(() => {
    let active = true;
    const confirmed = items.filter(booking => booking.status === 'CONFIRMED');
    if (!confirmed.length) {
      setQrCodes({});
      return () => { active = false; };
    }

    async function generateQRCodes() {
      try {
        const codes = await Promise.all(confirmed.map(async booking => {
          const ticket = {
            bookingId: booking.id,
            movie: booking.show.movie.title,
            theatre: booking.show.theatre.name,
            location: booking.show.theatre.location,
            showTime: booking.show.showTime,
            seats: booking.seats.map(seat => seat.seatNumber),
            totalAmount: booking.totalAmount,
            status: booking.status
          };
          const image = await QRCode.toDataURL(JSON.stringify(ticket), {
            errorCorrectionLevel: 'M',
            margin: 2,
            width: 180
          });
          return [booking.id, image];
        }));
        if (active) setQrCodes(Object.fromEntries(codes));
      } catch (e) {
        if (active) setError(`Could not generate ticket QR code: ${e.message}`);
      }
    }

    generateQRCodes();
    return () => { active = false; };
  }, [items]);

  async function cancelBooking(bookingId) {
    if (!window.confirm('Cancel this booking? The seats will become available again.')) return;
    setError('');
    try {
      const refund = await api(`/bookings/${bookingId}/cancel`, { method: 'POST' });
      setItems(current => current.map(booking => booking.id === bookingId
        ? {
            ...booking,
            status: 'CANCELLED',
            paymentStatus: refund.paymentStatus,
            refundAmount: refund.refundAmount,
            refundedAt: refund.refundedAt
          }
        : booking));
    } catch (e) { setError(e.message); }
  }

  return (
    <main><h1>My bookings</h1>{error && <p className="error">{error}</p>}
      {items.length === 0 ? <p>No bookings yet.</p> : items.map(b => (
        <article className={`history ${b.status === 'CANCELLED' ? 'history-cancelled' : ''}`} key={b.id}>
          <div className="history-heading"><h3>Booking #{b.id}</h3><span className={`booking-status ${b.status === 'CANCELLED' ? 'cancelled' : ''}`}>{b.status}</span></div>
          <p>{b.show.movie.title} · {b.show.theatre.name}</p>
          <p>Seats: {b.seats.map(s => s.seatNumber).join(', ')}</p>
          <p>Total: ₹{b.totalAmount} · {b.paymentStatus}</p>
          {b.refundedAt && <p className="refund-details">Refund recorded: ₹{b.refundAmount} · {new Date(b.refundedAt).toLocaleString()} <span>(simulated)</span></p>}
          {b.status === 'CONFIRMED' && <div className="ticket-qr">
            {qrCodes[b.id]
              ? <img src={qrCodes[b.id]} alt={`QR ticket for booking ${b.id}`}/>
              : <div className="qr-loading" aria-label="Generating ticket QR code"></div>}
            <div><p className="eyebrow">YOUR E-TICKET</p><b>Scan at the cinema</b><small>Booking #{b.id} · {b.seats.length} {b.seats.length === 1 ? 'seat' : 'seats'}</small></div>
          </div>}
          <div className="history-actions"><small>{new Date(b.bookedAt).toLocaleString()}</small>
            {b.status === 'CONFIRMED' && <button className="cancel-button" onClick={() => cancelBooking(b.id)}>Cancel booking</button>}
          </div>
        </article>
      ))}
    </main>
  );
}

export default function App() {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem('user') || 'null'));
  function logout() { localStorage.removeItem('user'); setUser(null); }
  return <>
    <Nav user={user} onLogout={logout}/>
    <Routes>
      <Route path="/" element={<Home/>}/>
      <Route path="/login" element={<Auth mode="login" setUser={setUser}/>}/>
      <Route path="/register" element={<Auth mode="register" setUser={setUser}/>}/>
      <Route path="/movies/:id" element={<MoviePage user={user}/>}/>
      <Route path="/shows/:id/seats" element={user ? <SeatsPage user={user}/> : <Auth mode="login" setUser={setUser}/>}/>
      <Route path="/history" element={user ? <History user={user}/> : <Auth mode="login" setUser={setUser}/>}/>
    </Routes>
    <footer>© 2026 CineVerse · Movie Ticket Booking System</footer>
  </>;
}
