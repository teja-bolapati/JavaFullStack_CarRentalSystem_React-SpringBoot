import { useEffect, useMemo, useState } from 'react'
import {
  ArrowRight,
  CalendarDays,
  Car,
  CheckCircle2,
  CircleDollarSign,
  Clock3,
  Fuel,
  Gauge,
  History,
  KeyRound,
  LogIn,
  LogOut,
  MapPin,
  Plus,
  Search,
  Settings2,
  ShieldCheck,
  Star,
  UserRound,
  Users,
  XCircle,
} from 'lucide-react'
import './App.css'

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api'

const currency = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 0,
})

const addDays = (days) => {
  const date = new Date()
  date.setDate(date.getDate() + days)
  return date.toISOString().slice(0, 10)
}

const addDaysFrom = (dateValue, days) => {
  const date = new Date(dateValue)
  date.setDate(date.getDate() + days)
  return date.toISOString().slice(0, 10)
}

const initialFilters = {
  pickupDate: addDays(1),
  returnDate: addDays(4),
  category: 'All',
}

const emptyCar = {
  brand: 'Audi',
  model: 'A8 L',
  category: 'Executive',
  year: 2025,
  seats: 5,
  transmission: '8-Speed Automatic',
  fuelType: 'Petrol Hybrid',
  mileage: 1200,
  pricePerDay: 22500,
  rating: 4.9,
  location: 'Bengaluru Signature Lounge',
  imageUrl:
    'https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=1400&q=85',
  description: 'A flagship sedan prepared for executive airport transfers and premium city travel.',
  features: 'Rear lounge seating,Matrix LED lighting,Premium audio',
  active: true,
}

const fallbackCars = [
  {
    id: 1,
    brand: 'Mercedes-Benz',
    model: 'S-Class',
    category: 'Executive',
    year: 2025,
    seats: 5,
    transmission: '9-Speed Automatic',
    fuelType: 'Petrol Hybrid',
    mileage: 5400,
    pricePerDay: 21500,
    rating: 4.95,
    location: 'Bengaluru Signature Lounge',
    imageUrl:
      'https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=1400&q=85',
    description: 'A quiet flagship sedan with chauffeur-grade rear comfort and a glass-smooth cabin.',
    features: ['Panoramic roof', 'Executive rear seats', 'Burmester audio'],
    available: true,
  },
  {
    id: 2,
    brand: 'Porsche',
    model: '911 Carrera',
    category: 'Sports',
    year: 2024,
    seats: 4,
    transmission: '8-Speed PDK',
    fuelType: 'Petrol',
    mileage: 3100,
    pricePerDay: 32500,
    rating: 4.98,
    location: 'Mumbai Coastal Garage',
    imageUrl:
      'https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=1400&q=85',
    description: 'A precise sports coupe tuned for weekend escapes and high-touch arrivals.',
    features: ['Sport Chrono', 'Adaptive suspension', 'Ceramic brakes'],
    available: true,
  },
  {
    id: 3,
    brand: 'Range Rover',
    model: 'Autobiography',
    category: 'SUV',
    year: 2025,
    seats: 5,
    transmission: '8-Speed Automatic',
    fuelType: 'Diesel Hybrid',
    mileage: 6200,
    pricePerDay: 28500,
    rating: 4.92,
    location: 'Delhi Aerocity Atelier',
    imageUrl:
      'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=1400&q=85',
    description: 'A commanding luxury SUV with deep leather seating and refined long-distance composure.',
    features: ['Air suspension', 'Massage seats', 'Terrain response'],
    available: true,
  },
]

async function apiRequest(path, options = {}, token) {
  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(options.headers ?? {}),
    },
  })
  const text = await response.text()
  const data = text ? JSON.parse(text) : null

  if (!response.ok) {
    throw new Error(data?.message || data?.error || `Request failed with ${response.status}`)
  }

  return data
}

function App() {
  const [auth, setAuth] = useState(() => {
    const stored = localStorage.getItem('luxdrive.auth')
    return stored ? JSON.parse(stored) : null
  })
  const [filters, setFilters] = useState(initialFilters)
  const [cars, setCars] = useState([])
  const [selectedCar, setSelectedCar] = useState(null)
  const [bookings, setBookings] = useState([])
  const [adminBookings, setAdminBookings] = useState([])
  const [stats, setStats] = useState(null)
  const [message, setMessage] = useState('')
  const [apiOnline, setApiOnline] = useState(true)
  const [loading, setLoading] = useState(false)

  const isAdmin = auth?.user?.role === 'ADMIN'
  const duration = useMemo(() => {
    const start = new Date(filters.pickupDate)
    const end = new Date(filters.returnDate)
    const days = Math.ceil((end - start) / 86400000)
    return Number.isFinite(days) && days > 0 ? days : 0
  }, [filters.pickupDate, filters.returnDate])

  const categories = useMemo(() => {
    const unique = new Set(cars.map((car) => car.category))
    return ['All', ...Array.from(unique)]
  }, [cars])

  const visibleCars = useMemo(() => {
    if (filters.category === 'All') {
      return cars
    }
    return cars.filter((car) => car.category === filters.category)
  }, [cars, filters.category])

  useEffect(() => {
    loadCars(filters)
  }, [filters.pickupDate, filters.returnDate, filters.category])

  useEffect(() => {
    if (!auth) {
      setBookings([])
      setAdminBookings([])
      setStats(null)
      return
    }
    refreshBookings(auth)
    if (auth.user.role === 'ADMIN') {
      refreshAdmin(auth)
    }
  }, [auth])

  useEffect(() => {
    if (!selectedCar && cars.length > 0) {
      setSelectedCar(cars[0])
    }
  }, [cars, selectedCar])

  const saveAuth = (payload) => {
    setAuth(payload)
    localStorage.setItem('luxdrive.auth', JSON.stringify(payload))
  }

  const signOut = () => {
    setAuth(null)
    localStorage.removeItem('luxdrive.auth')
    setMessage('Signed out')
  }

  async function loadCars(nextFilters) {
    const params = new URLSearchParams()
    params.set('pickupDate', nextFilters.pickupDate)
    params.set('returnDate', nextFilters.returnDate)
    if (nextFilters.category !== 'All') {
      params.set('category', nextFilters.category)
    }

    try {
      const data = await apiRequest(`/cars?${params}`)
      setApiOnline(true)
      setCars(data)
      if (selectedCar) {
        const updated = data.find((car) => car.id === selectedCar.id)
        setSelectedCar(updated ?? data[0] ?? null)
      }
    } catch (error) {
      setApiOnline(false)
      setCars(fallbackCars)
      setMessage('Backend is offline. Start Spring Boot to enable live bookings.')
    }
  }

  async function refreshBookings(currentAuth = auth) {
    if (!currentAuth) {
      return
    }
    try {
      const data = await apiRequest('/bookings/me', {}, currentAuth.token)
      setBookings(data)
    } catch (error) {
      setMessage(error.message)
    }
  }

  async function refreshAdmin(currentAuth = auth) {
    if (!currentAuth || currentAuth.user.role !== 'ADMIN') {
      return
    }
    try {
      const [bookingData, statData] = await Promise.all([
        apiRequest('/admin/bookings', {}, currentAuth.token),
        apiRequest('/admin/stats', {}, currentAuth.token),
      ])
      setAdminBookings(bookingData)
      setStats(statData)
    } catch (error) {
      setMessage(error.message)
    }
  }

  async function handleBook(car) {
    setSelectedCar(car)
    if (!auth) {
      setMessage('Login to reserve this vehicle')
      return
    }
    setLoading(true)
    try {
      const booking = await apiRequest(
        '/bookings',
        {
          method: 'POST',
          body: JSON.stringify({
            carId: car.id,
            pickupDate: filters.pickupDate,
            returnDate: filters.returnDate,
            pickupLocation: car.location,
          }),
        },
        auth.token,
      )
      setMessage(`Booking #${booking.id} confirmed`)
      await refreshBookings()
      await loadCars(filters)
    } catch (error) {
      setMessage(error.message)
    } finally {
      setLoading(false)
    }
  }

  async function updateBookingStatus(id, status) {
    try {
      await apiRequest(
        `/admin/bookings/${id}/status`,
        {
          method: 'PATCH',
          body: JSON.stringify({ status }),
        },
        auth.token,
      )
      setMessage(`Booking #${id} marked ${status.toLowerCase()}`)
      await refreshAdmin()
    } catch (error) {
      setMessage(error.message)
    }
  }

  return (
    <main className="app-shell">
      <header className="topbar">
        <div className="brand-lockup">
          <div className="brand-mark">
            <Car size={22} />
          </div>
          <div>
            <span>LuxDrive</span>
            <small>Premium rentals</small>
          </div>
        </div>
        <div className="session-strip">
          {auth ? (
            <>
              <span className="role-pill">{auth.user.role}</span>
              <span>{auth.user.fullName}</span>
              <button className="icon-button" type="button" onClick={signOut} aria-label="Sign out">
                <LogOut size={18} />
              </button>
            </>
          ) : (
            <span>Guest session</span>
          )}
        </div>
      </header>

      <section className="command-band">
        <div className="command-copy">
          <p className="eyebrow">Car Rental System</p>
          <h1>Reserve luxury vehicles with live availability and role-based operations.</h1>
          <div className="trust-row">
            <span>
              <ShieldCheck size={16} /> Verified fleet
            </span>
            <span>
              <Clock3 size={16} /> Instant confirmation
            </span>
            <span>
              <CircleDollarSign size={16} /> Duration pricing
            </span>
          </div>
        </div>

        <div className="search-console">
          <label>
            <CalendarDays size={17} />
            <span>Pickup</span>
            <input
              type="date"
              value={filters.pickupDate}
              min={addDays(0)}
              onChange={(event) =>
                setFilters((value) => ({
                  ...value,
                  pickupDate: event.target.value,
                  returnDate:
                    value.returnDate <= event.target.value ? addDaysFrom(event.target.value, 1) : value.returnDate,
                }))
              }
            />
          </label>
          <label>
            <CalendarDays size={17} />
            <span>Return</span>
            <input
              type="date"
              value={filters.returnDate}
              min={filters.pickupDate}
              onChange={(event) => setFilters((value) => ({ ...value, returnDate: event.target.value }))}
            />
          </label>
          <label>
            <Settings2 size={17} />
            <span>Class</span>
            <select
              value={filters.category}
              onChange={(event) => setFilters((value) => ({ ...value, category: event.target.value }))}
            >
              {categories.map((category) => (
                <option key={category}>{category}</option>
              ))}
            </select>
          </label>
          <button className="primary-button" type="button" onClick={() => loadCars(filters)}>
            <Search size={18} />
            Check
          </button>
        </div>
      </section>

      {message && (
        <div className={`notice ${apiOnline ? 'notice-good' : 'notice-warn'}`}>
          {apiOnline ? <CheckCircle2 size={18} /> : <XCircle size={18} />}
          <span>{message}</span>
          <button type="button" onClick={() => setMessage('')} aria-label="Dismiss message">
            Close
          </button>
        </div>
      )}

      <section className="workspace-grid">
        <div className="fleet-zone">
          <div className="section-heading">
            <div>
              <p className="eyebrow">Available collection</p>
              <h2>{visibleCars.length} vehicles matched</h2>
            </div>
            <span className="duration-chip">
              <CalendarDays size={16} />
              {duration} days
            </span>
          </div>

          <div className="fleet-grid">
            {visibleCars.map((car) => (
              <CarCard
                key={car.id}
                car={car}
                duration={duration}
                active={selectedCar?.id === car.id}
                loading={loading}
                onSelect={() => setSelectedCar(car)}
                onBook={() => handleBook(car)}
              />
            ))}
          </div>
        </div>

        <aside className="side-rail">
          <ReservationPanel
            auth={auth}
            car={selectedCar}
            duration={duration}
            filters={filters}
            loading={loading}
            onBook={handleBook}
          />
          <AuthPanel auth={auth} onAuth={saveAuth} onMessage={setMessage} />
        </aside>
      </section>

      <section className="history-zone">
        <BookingHistory bookings={bookings} auth={auth} />
      </section>

      {isAdmin && (
        <AdminPanel
          stats={stats}
          cars={cars}
          bookings={adminBookings}
          token={auth.token}
          onStatusChange={updateBookingStatus}
          onCreated={async () => {
            await loadCars(filters)
            await refreshAdmin()
          }}
          onMessage={setMessage}
        />
      )}
    </main>
  )
}

function CarCard({ car, duration, active, loading, onSelect, onBook }) {
  const total = Number(car.pricePerDay) * duration
  return (
    <article className={`car-card ${active ? 'is-active' : ''}`}>
      <button className="image-button" type="button" onClick={onSelect} aria-label={`View ${car.brand} ${car.model}`}>
        <img src={car.imageUrl} alt={`${car.brand} ${car.model}`} />
      </button>
      <div className="car-card-body">
        <div className="car-title-row">
          <div>
            <p>{car.category}</p>
            <h3>
              {car.brand} {car.model}
            </h3>
          </div>
          <span className={car.available ? 'status available' : 'status unavailable'}>
            {car.available ? 'Available' : 'Booked'}
          </span>
        </div>
        <p className="car-description">{car.description}</p>
        <div className="spec-grid">
          <span>
            <Users size={16} />
            {car.seats} seats
          </span>
          <span>
            <Fuel size={16} />
            {car.fuelType}
          </span>
          <span>
            <Gauge size={16} />
            {car.mileage.toLocaleString()} km
          </span>
          <span>
            <Star size={16} />
            {Number(car.rating).toFixed(2)}
          </span>
        </div>
        <div className="card-footer">
          <div>
            <strong>{currency.format(Number(car.pricePerDay))}</strong>
            <span>per day</span>
          </div>
          <button
            className="secondary-button"
            type="button"
            disabled={!car.available || loading}
            onClick={onBook}
          >
            <KeyRound size={17} />
            {duration > 0 ? currency.format(total) : 'Reserve'}
          </button>
        </div>
      </div>
    </article>
  )
}

function ReservationPanel({ auth, car, duration, filters, loading, onBook }) {
  if (!car) {
    return null
  }

  const total = duration * Number(car.pricePerDay)

  return (
    <section className="reservation-panel">
      <div className="section-heading compact">
        <div>
          <p className="eyebrow">Selected vehicle</p>
          <h2>
            {car.brand} {car.model}
          </h2>
        </div>
        <span className={car.available ? 'status available' : 'status unavailable'}>
          {car.available ? 'Ready' : 'Reserved'}
        </span>
      </div>
      <img src={car.imageUrl} alt={`${car.brand} ${car.model}`} />
      <div className="quote-list">
        <span>
          <MapPin size={16} />
          {car.location}
        </span>
        <span>
          <CalendarDays size={16} />
          {filters.pickupDate} to {filters.returnDate}
        </span>
        <span>
          <CircleDollarSign size={16} />
          {currency.format(Number(car.pricePerDay))} x {duration} days
        </span>
      </div>
      <div className="total-row">
        <span>Total estimate</span>
        <strong>{currency.format(total)}</strong>
      </div>
      <button
        className="primary-button full"
        type="button"
        disabled={!car.available || loading}
        onClick={() => onBook(car)}
      >
        <ArrowRight size={18} />
        {auth ? 'Confirm booking' : 'Login to reserve'}
      </button>
    </section>
  )
}

function AuthPanel({ auth, onAuth, onMessage }) {
  const [mode, setMode] = useState('login')
  const [form, setForm] = useState({
    fullName: '',
    email: 'user@luxdrive.com',
    phone: '+91 90000 10002',
    password: 'User@123',
  })
  const [busy, setBusy] = useState(false)

  if (auth) {
    return (
      <section className="auth-panel">
        <div className="section-heading compact">
          <div>
            <p className="eyebrow">Account</p>
            <h2>{auth.user.fullName}</h2>
          </div>
          <UserRound size={22} />
        </div>
        <div className="profile-lines">
          <span>{auth.user.email}</span>
          <span>{auth.user.phone}</span>
          <strong>{auth.user.role}</strong>
        </div>
      </section>
    )
  }

  const quickFill = (kind) => {
    setMode('login')
    setForm((value) => ({
      ...value,
      email: kind === 'admin' ? 'admin@luxdrive.com' : 'user@luxdrive.com',
      password: kind === 'admin' ? 'Admin@123' : 'User@123',
    }))
  }

  const submit = async (event) => {
    event.preventDefault()
    setBusy(true)
    try {
      const payload =
        mode === 'register'
          ? form
          : {
              email: form.email,
              password: form.password,
            }
      const data = await apiRequest(`/auth/${mode}`, {
        method: 'POST',
        body: JSON.stringify(payload),
      })
      onAuth(data)
      onMessage(`Welcome, ${data.user.fullName}`)
    } catch (error) {
      onMessage(error.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="auth-panel">
      <div className="section-heading compact">
        <div>
          <p className="eyebrow">Login</p>
          <h2>{mode === 'login' ? 'Access portal' : 'Create account'}</h2>
        </div>
        <LogIn size={22} />
      </div>

      <div className="segmented">
        <button className={mode === 'login' ? 'active' : ''} type="button" onClick={() => setMode('login')}>
          Login
        </button>
        <button className={mode === 'register' ? 'active' : ''} type="button" onClick={() => setMode('register')}>
          Register
        </button>
      </div>

      <form className="auth-form" onSubmit={submit}>
        {mode === 'register' && (
          <>
            <input
              value={form.fullName}
              placeholder="Full name"
              onChange={(event) => setForm((value) => ({ ...value, fullName: event.target.value }))}
            />
            <input
              value={form.phone}
              placeholder="Phone"
              onChange={(event) => setForm((value) => ({ ...value, phone: event.target.value }))}
            />
          </>
        )}
        <input
          type="email"
          value={form.email}
          placeholder="Email"
          onChange={(event) => setForm((value) => ({ ...value, email: event.target.value }))}
        />
        <input
          type="password"
          value={form.password}
          placeholder="Password"
          onChange={(event) => setForm((value) => ({ ...value, password: event.target.value }))}
        />
        <button className="primary-button full" type="submit" disabled={busy}>
          <KeyRound size={17} />
          {busy ? 'Please wait' : mode === 'login' ? 'Login' : 'Register'}
        </button>
      </form>

      <div className="demo-row">
        <button type="button" onClick={() => quickFill('user')}>
          Customer demo
        </button>
        <button type="button" onClick={() => quickFill('admin')}>
          Admin demo
        </button>
      </div>
    </section>
  )
}

function BookingHistory({ bookings, auth }) {
  return (
    <section className="booking-history">
      <div className="section-heading">
        <div>
          <p className="eyebrow">Booking history</p>
          <h2>{auth ? `${bookings.length} reservations` : 'Login required'}</h2>
        </div>
        <History size={23} />
      </div>
      <div className="history-table">
        {bookings.length === 0 ? (
          <div className="empty-state">
            <CalendarDays size={22} />
            <span>No bookings yet</span>
          </div>
        ) : (
          bookings.map((booking) => <BookingRow booking={booking} key={booking.id} />)
        )}
      </div>
    </section>
  )
}

function BookingRow({ booking, actions }) {
  return (
    <div className="booking-row">
      <img src={booking.carImageUrl} alt={booking.carName} />
      <div>
        <strong>{booking.carName}</strong>
        <span>{booking.customerName}</span>
      </div>
      <div>
        <strong>{booking.pickupDate}</strong>
        <span>{booking.returnDate}</span>
      </div>
      <div>
        <strong>{currency.format(Number(booking.totalPrice))}</strong>
        <span>{booking.durationDays} days</span>
      </div>
      {actions ? (
        actions
      ) : (
        <span className={`status ${booking.status === 'CANCELLED' ? 'unavailable' : 'available'}`}>
          {booking.status}
        </span>
      )}
    </div>
  )
}

function AdminPanel({ stats, cars, bookings, token, onStatusChange, onCreated, onMessage }) {
  const [form, setForm] = useState(emptyCar)
  const [saving, setSaving] = useState(false)

  const submitCar = async (event) => {
    event.preventDefault()
    setSaving(true)
    try {
      await apiRequest(
        '/admin/cars',
        {
          method: 'POST',
          body: JSON.stringify({
            ...form,
            pricePerDay: Number(form.pricePerDay),
            rating: Number(form.rating),
            mileage: Number(form.mileage),
            seats: Number(form.seats),
            year: Number(form.year),
            features: String(form.features)
              .split(',')
              .map((feature) => feature.trim())
              .filter(Boolean),
          }),
        },
        token,
      )
      onMessage('Vehicle added to fleet')
      setForm(emptyCar)
      await onCreated()
    } catch (error) {
      onMessage(error.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <section className="admin-zone">
      <div className="section-heading">
        <div>
          <p className="eyebrow">Admin operations</p>
          <h2>Fleet and booking control</h2>
        </div>
        <ShieldCheck size={24} />
      </div>

      <div className="metric-grid">
        <Metric icon={<Car size={20} />} label="Cars" value={stats?.cars ?? cars.length} />
        <Metric icon={<CalendarDays size={20} />} label="Bookings" value={stats?.bookings ?? bookings.length} />
        <Metric icon={<Users size={20} />} label="Customers" value={stats?.customers ?? 0} />
        <Metric
          icon={<CircleDollarSign size={20} />}
          label="Revenue"
          value={currency.format(Number(stats?.revenue ?? 0))}
        />
      </div>

      <div className="admin-grid">
        <form className="fleet-form" onSubmit={submitCar}>
          <div className="section-heading compact">
            <div>
              <p className="eyebrow">Inventory</p>
              <h2>Add vehicle</h2>
            </div>
            <Plus size={22} />
          </div>
          <div className="form-grid">
            {[
              ['brand', 'Brand'],
              ['model', 'Model'],
              ['category', 'Class'],
              ['year', 'Year'],
              ['seats', 'Seats'],
              ['transmission', 'Transmission'],
              ['fuelType', 'Fuel'],
              ['mileage', 'Mileage'],
              ['pricePerDay', 'Price per day'],
              ['rating', 'Rating'],
              ['location', 'Location'],
              ['imageUrl', 'Image URL'],
            ].map(([key, label]) => (
              <label key={key}>
                <span>{label}</span>
                <input
                  value={form[key]}
                  onChange={(event) => setForm((value) => ({ ...value, [key]: event.target.value }))}
                />
              </label>
            ))}
          </div>
          <label className="wide-label">
            <span>Description</span>
            <textarea
              value={form.description}
              onChange={(event) => setForm((value) => ({ ...value, description: event.target.value }))}
            />
          </label>
          <label className="wide-label">
            <span>Features</span>
            <input
              value={form.features}
              onChange={(event) => setForm((value) => ({ ...value, features: event.target.value }))}
            />
          </label>
          <button className="primary-button full" type="submit" disabled={saving}>
            <Plus size={18} />
            {saving ? 'Saving' : 'Add to fleet'}
          </button>
        </form>

        <div className="admin-bookings">
          <div className="section-heading compact">
            <div>
              <p className="eyebrow">Reservations</p>
              <h2>All bookings</h2>
            </div>
            <CalendarDays size={22} />
          </div>
          <div className="history-table admin-table">
            {bookings.map((booking) => (
              <BookingRow
                booking={booking}
                key={booking.id}
                actions={
                  <select value={booking.status} onChange={(event) => onStatusChange(booking.id, event.target.value)}>
                    <option>CONFIRMED</option>
                    <option>ACTIVE</option>
                    <option>COMPLETED</option>
                    <option>CANCELLED</option>
                  </select>
                }
              />
            ))}
          </div>
        </div>
      </div>
    </section>
  )
}

function Metric({ icon, label, value }) {
  return (
    <div className="metric">
      {icon}
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  )
}

export default App
