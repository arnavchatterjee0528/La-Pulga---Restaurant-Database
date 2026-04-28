import { BrowserRouter, Routes, Route, Link, useLocation } from 'react-router';
import { useState } from 'react';
import { motion, AnimatePresence } from 'motion/react';
import { ChefHat, Users, UtensilsCrossed, Receipt, Sparkles } from 'lucide-react';
import WelcomePage from './components/WelcomePage';
import CustomersPage from './components/CustomersPage';
import MenuPage from './components/MenuPage';
import OrdersPage from './components/OrdersPage';

function Navigation() {
  const location = useLocation();

  const navItems = [
    { path: '/', label: 'Home', icon: ChefHat },
    { path: '/customers', label: 'Customers', icon: Users },
    { path: '/menu', label: 'Menu', icon: UtensilsCrossed },
    { path: '/orders', label: 'Orders', icon: Receipt },
  ];

  return (
    <nav className="fixed top-0 left-0 right-0 z-50 bg-[#FAF7F2]/95 backdrop-blur-md border-b border-[#2C2416]/10">
      <div className="max-w-7xl mx-auto px-6 py-4">
        <div className="flex items-center justify-between">
          <Link to="/" className="flex items-center gap-3 group">
            <div className="relative">
              <ChefHat className="w-8 h-8 text-[#C17A4F] transition-transform group-hover:scale-110" />
              <Sparkles className="w-4 h-4 text-[#D4A574] absolute -top-1 -right-1 opacity-0 group-hover:opacity-100 transition-opacity" />
            </div>
            <div>
              <h1 className="text-2xl text-[#2C2416] leading-none">La Trattoria</h1>
              <p className="text-xs text-[#6B5D4F] font-sans tracking-wider">MANAGEMENT</p>
            </div>
          </Link>

          <div className="flex gap-2">
            {navItems.map((item) => {
              const Icon = item.icon;
              const isActive = location.pathname === item.path;

              return (
                <Link
                  key={item.path}
                  to={item.path}
                  className="relative px-5 py-2.5 rounded-lg transition-all duration-300"
                >
                  {isActive && (
                    <motion.div
                      layoutId="activeNav"
                      className="absolute inset-0 bg-[#C17A4F] rounded-lg shadow-lg"
                      transition={{ type: 'spring', bounce: 0.2, duration: 0.6 }}
                    />
                  )}
                  <span className={`relative flex items-center gap-2 font-sans text-sm transition-colors ${
                    isActive ? 'text-white' : 'text-[#6B5D4F] hover:text-[#C17A4F]'
                  }`}>
                    <Icon className="w-4 h-4" />
                    {item.label}
                  </span>
                </Link>
              );
            })}
          </div>
        </div>
      </div>
    </nav>
  );
}

function PageWrapper({ children }: { children: React.ReactNode }) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -20 }}
      transition={{ duration: 0.5, ease: [0.22, 1, 0.36, 1] }}
      className="pt-24 pb-12 px-6 min-h-screen"
    >
      <div className="max-w-7xl mx-auto">
        {children}
      </div>
    </motion.div>
  );
}

function AppContent() {
  const location = useLocation();

  return (
    <div className="min-h-screen bg-[#FAF7F2] relative overflow-hidden">
      {/* Background decorative elements */}
      <div className="fixed inset-0 pointer-events-none opacity-[0.03]">
        <div className="absolute inset-0" style={{
          backgroundImage: `url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%232C2416' fill-opacity='1'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E")`,
        }} />
      </div>

      <div className="fixed top-20 right-10 w-64 h-64 bg-[#C17A4F]/5 rounded-full blur-3xl" />
      <div className="fixed bottom-20 left-10 w-96 h-96 bg-[#7A9B76]/5 rounded-full blur-3xl" />

      <Navigation />

      <AnimatePresence mode="wait">
        <Routes location={location} key={location.pathname}>
          <Route path="/" element={<PageWrapper><WelcomePage /></PageWrapper>} />
          <Route path="/customers" element={<PageWrapper><CustomersPage /></PageWrapper>} />
          <Route path="/menu" element={<PageWrapper><MenuPage /></PageWrapper>} />
          <Route path="/orders" element={<PageWrapper><OrdersPage /></PageWrapper>} />
        </Routes>
      </AnimatePresence>
    </div>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AppContent />
    </BrowserRouter>
  );
}
