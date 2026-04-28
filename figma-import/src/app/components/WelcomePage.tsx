import { motion } from 'motion/react';
import { Sparkles, Utensils, ArrowRight } from 'lucide-react';
import { Link } from 'react-router';

export default function WelcomePage() {
  return (
    <div className="space-y-12">
      {/* Hero Section */}
      <motion.div
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        transition={{ duration: 0.8, ease: [0.22, 1, 0.36, 1] }}
        className="relative"
      >
        <div className="absolute -top-6 -left-6 w-32 h-32 opacity-10">
          <svg viewBox="0 0 100 100" className="w-full h-full text-[#C17A4F]">
            <path
              d="M50 10 L60 40 L90 45 L65 65 L72 95 L50 80 L28 95 L35 65 L10 45 L40 40 Z"
              fill="currentColor"
            />
          </svg>
        </div>

        <div className="relative bg-white rounded-2xl shadow-xl border border-[#2C2416]/10 overflow-hidden">
          <div className="absolute top-0 left-0 right-0 h-2 bg-gradient-to-r from-[#C17A4F] via-[#D4A574] to-[#7A9B76]" />

          <div className="p-12">
            <div className="flex items-start gap-6">
              <div className="flex-shrink-0">
                <div className="w-20 h-20 bg-gradient-to-br from-[#C17A4F] to-[#D4A574] rounded-2xl flex items-center justify-center shadow-lg transform rotate-3">
                  <Utensils className="w-10 h-10 text-white" />
                </div>
              </div>

              <div className="flex-1">
                <motion.h1
                  initial={{ opacity: 0, y: 20 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: 0.2 }}
                  className="text-5xl mb-4 text-[#2C2416]"
                >
                  Welcome to La Trattoria
                </motion.h1>

                <motion.p
                  initial={{ opacity: 0, y: 20 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: 0.3 }}
                  className="text-lg text-[#6B5D4F] leading-relaxed max-w-3xl"
                >
                  This demo app connects a browser UI to Java Servlets, JDBC, and MySQL. Use the links above to manage customers, menu items, and orders (bills are generated automatically).
                </motion.p>
              </div>
            </div>
          </div>
        </div>
      </motion.div>

      {/* Quick Links */}
      <motion.div
        initial={{ opacity: 0, y: 30 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.6, duration: 0.8 }}
        className="grid grid-cols-1 md:grid-cols-3 gap-6"
      >
        {[
          { to: '/customers', label: 'Manage Customers', color: 'from-[#C17A4F] to-[#B85C50]', icon: '👥' },
          { to: '/menu', label: 'Update Menu', color: 'from-[#7A9B76] to-[#6B8B67]', icon: '🍽️' },
          { to: '/orders', label: 'Place Orders', color: 'from-[#D4A574] to-[#C17A4F]', icon: '📋' },
        ].map((link, index) => (
          <Link
            key={link.to}
            to={link.to}
            className="group relative bg-white rounded-xl shadow-md border border-[#2C2416]/10 p-8 overflow-hidden transition-all hover:shadow-xl hover:-translate-y-1"
          >
            <div className={`absolute inset-0 bg-gradient-to-br ${link.color} opacity-0 group-hover:opacity-5 transition-opacity`} />

            <div className="relative">
              <div className="text-5xl mb-4 transform transition-transform group-hover:scale-110">
                {link.icon}
              </div>
              <h3 className="text-xl mb-2 text-[#2C2416]">{link.label}</h3>
              <div className="flex items-center gap-2 text-[#C17A4F] font-sans text-sm opacity-0 group-hover:opacity-100 transition-opacity">
                Get started <ArrowRight className="w-4 h-4" />
              </div>
            </div>
          </Link>
        ))}
      </motion.div>

      {/* Decorative Bottom Element */}
      <div className="flex justify-center opacity-20">
        <Sparkles className="w-6 h-6 text-[#C17A4F]" />
      </div>
    </div>
  );
}
