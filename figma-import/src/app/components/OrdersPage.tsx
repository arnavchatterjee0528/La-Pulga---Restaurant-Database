import { useState } from 'react';
import { motion } from 'motion/react';
import { Receipt, ShoppingCart, Trash2, CheckCircle } from 'lucide-react';
import { Input } from './ui/input';
import { Button } from './ui/button';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from './ui/select';

interface MenuItem {
  name: string;
  price: number;
}

interface Order {
  orderId: number;
  customer: string;
  date: string;
  billId: number;
  total: number;
}

const menuItems: MenuItem[] = [
  { name: 'Brownie', price: 3.49 },
  { name: 'Cheese burger', price: 5.00 },
  { name: 'Cheesecake', price: 5.49 },
  { name: 'Chicken Biryani', price: 6.00 },
  { name: 'Chicken Burger', price: 9.99 },
  { name: 'Chicken Nuggets', price: 5.99 },
  { name: 'Chilli Chicken', price: 5.00 },
  { name: 'Veg Burger', price: 7.49 },
];

const customers = [
  { id: 10, name: 'Arnav Chatterjee' },
  { id: 12, name: 'messi' },
  { id: 13, name: 'Nandu' },
  { id: 15, name: 'Priya Maam' },
  { id: 16, name: 'Debaasish' },
];

export default function OrdersPage() {
  const [selectedCustomer, setSelectedCustomer] = useState<string>('');
  const [quantities, setQuantities] = useState<{ [key: string]: number }>(
    menuItems.reduce((acc, item) => ({ ...acc, [item.name]: 0 }), {})
  );

  const [orders, setOrders] = useState<Order[]>([
    { orderId: 11, customer: 'Debaasish', date: '2026-04-19T10:42:51', billId: 11, total: 15.48 },
    { orderId: 10, customer: 'messi', date: '2026-04-19T12:41:52', billId: 10, total: 23.47 },
    { orderId: 9, customer: 'Priya Maam', date: '2026-04-19T18:03:08', billId: 9, total: 29.99 },
    { orderId: 6, customer: 'Arnav Chatterjee', date: '2026-04-19T17:39:04', billId: 6, total: 19.97 },
    { orderId: 5, customer: 'Nandu', date: '2026-04-19T16:57:03', billId: 5, total: 11.47 },
    { orderId: 4, customer: 'Arnav Chatterjee', date: '2026-04-19T10:17:30', billId: 4, total: 1.00 },
    { orderId: 3, customer: 'messi', date: '2026-04-14T23:43:36', billId: 3, total: 29.97 },
    { orderId: 1, customer: 'Arnav Chatterjee', date: '2026-04-14T21:41:36', billId: 1, total: 16.48 },
  ]);

  const handleQuantityChange = (itemName: string, value: string) => {
    const qty = parseInt(value) || 0;
    setQuantities({ ...quantities, [itemName]: qty });
  };

  const calculateTotal = () => {
    return menuItems.reduce((sum, item) => {
      return sum + (item.price * (quantities[item.name] || 0));
    }, 0);
  };

  const handlePlaceOrder = () => {
    if (!selectedCustomer) {
      alert('Please select a customer');
      return;
    }

    const total = calculateTotal();
    if (total === 0) {
      alert('Please add at least one item');
      return;
    }

    const newOrderId = Math.max(...orders.map(o => o.orderId), 0) + 1;
    const newOrder: Order = {
      orderId: newOrderId,
      customer: customers.find(c => c.id.toString() === selectedCustomer)?.name || '',
      date: new Date().toISOString(),
      billId: newOrderId,
      total: total,
    };

    setOrders([newOrder, ...orders]);
    setQuantities(menuItems.reduce((acc, item) => ({ ...acc, [item.name]: 0 }), {}));
    setSelectedCustomer('');
  };

  const handleDeleteOrder = (orderId: number) => {
    setOrders(orders.filter(o => o.orderId !== orderId));
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleString('en-US', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
    });
  };

  return (
    <div className="space-y-8">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center gap-4"
      >
        <div className="w-16 h-16 bg-gradient-to-br from-[#D4A574] to-[#C17A4F] rounded-2xl flex items-center justify-center shadow-lg">
          <Receipt className="w-8 h-8 text-white" />
        </div>
        <div>
          <h1 className="text-5xl text-[#2C2416]">Orders</h1>
          <p className="text-[#6B5D4F] mt-1">Process and manage orders</p>
        </div>
      </motion.div>

      {/* Place Order Card */}
      <motion.div
        initial={{ opacity: 0, y: 30 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="bg-white rounded-2xl shadow-lg border border-[#2C2416]/10 overflow-hidden"
      >
        <div className="bg-gradient-to-r from-[#D4A574]/10 to-[#C17A4F]/10 px-8 py-5 border-b border-[#2C2416]/10">
          <div className="flex items-center gap-3">
            <ShoppingCart className="w-5 h-5 text-[#C17A4F]" />
            <h2 className="text-2xl text-[#2C2416]">Place Order</h2>
          </div>
        </div>

        <div className="p-8 space-y-8">
          {/* Customer Selection */}
          <div>
            <label className="block text-[#6B5D4F] mb-3">Customer</label>
            <Select value={selectedCustomer} onValueChange={setSelectedCustomer}>
              <SelectTrigger className="bg-[#FAF7F2] border-[#2C2416]/20 focus:border-[#C17A4F]">
                <SelectValue placeholder="Select a customer" />
              </SelectTrigger>
              <SelectContent>
                {customers.map((customer) => (
                  <SelectItem key={customer.id} value={customer.id.toString()}>
                    {customer.name} (#{customer.id})
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>

          {/* Quantities */}
          <div>
            <label className="block text-[#6B5D4F] mb-4">Quantities</label>
            <p className="text-sm text-[#6B5D4F] italic mb-6">Enter 0 to skip an item.</p>

            <div className="bg-[#FAF7F2] rounded-xl border border-[#2C2416]/10 overflow-hidden">
              <div className="grid grid-cols-3 gap-px bg-[#2C2416]/10">
                <div className="bg-[#FAF7F2] px-6 py-3">
                  <span className="text-[#6B5D4F] font-sans text-sm">Item</span>
                </div>
                <div className="bg-[#FAF7F2] px-6 py-3">
                  <span className="text-[#6B5D4F] font-sans text-sm">Price</span>
                </div>
                <div className="bg-[#FAF7F2] px-6 py-3">
                  <span className="text-[#6B5D4F] font-sans text-sm">Qty</span>
                </div>
              </div>

              <div className="grid grid-cols-3 gap-px bg-[#2C2416]/10">
                {menuItems.map((item, index) => (
                  <motion.div
                    key={item.name}
                    initial={{ opacity: 0 }}
                    animate={{ opacity: 1 }}
                    transition={{ delay: 0.2 + index * 0.03 }}
                    className="contents"
                  >
                    <div className="bg-white px-6 py-4 flex items-center">
                      <span className="text-[#2C2416]">{item.name}</span>
                    </div>
                    <div className="bg-white px-6 py-4 flex items-center">
                      <span className="text-[#7A9B76] font-sans">${item.price.toFixed(2)}</span>
                    </div>
                    <div className="bg-white px-6 py-4">
                      <Input
                        type="number"
                        min="0"
                        value={quantities[item.name]}
                        onChange={(e) => handleQuantityChange(item.name, e.target.value)}
                        className="w-24 bg-[#FAF7F2] border-[#2C2416]/20 text-center"
                      />
                    </div>
                  </motion.div>
                ))}
              </div>
            </div>

            {/* Total */}
            <div className="mt-6 flex justify-end">
              <div className="bg-gradient-to-r from-[#C17A4F]/10 to-[#D4A574]/10 rounded-xl px-8 py-4 border border-[#C17A4F]/20">
                <div className="flex items-baseline gap-3">
                  <span className="text-[#6B5D4F] font-sans text-sm uppercase tracking-wider">Total:</span>
                  <span className="text-3xl text-[#C17A4F] font-display">${calculateTotal().toFixed(2)}</span>
                </div>
              </div>
            </div>
          </div>

          <Button
            onClick={handlePlaceOrder}
            className="w-full md:w-auto bg-gradient-to-r from-[#C17A4F] to-[#D4A574] hover:from-[#B06940] hover:to-[#C17A4F] text-white shadow-md hover:shadow-lg transition-all text-lg py-6 px-12"
          >
            <CheckCircle className="w-5 h-5 mr-2" />
            Place Order
          </Button>
        </div>
      </motion.div>

      {/* Orders + Bills Table */}
      <motion.div
        initial={{ opacity: 0, y: 30 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.3 }}
        className="bg-white rounded-2xl shadow-lg border border-[#2C2416]/10 overflow-hidden"
      >
        <div className="bg-gradient-to-r from-[#7A9B76]/10 to-[#C17A4F]/10 px-8 py-5 border-b border-[#2C2416]/10">
          <h2 className="text-2xl text-[#2C2416]">Orders + Bills</h2>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-[#2C2416]/10 bg-[#FAF7F2]/50">
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Order</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Customer</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Date</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Bill</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Total</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Delete</th>
              </tr>
            </thead>
            <tbody>
              {orders.map((order, index) => (
                <motion.tr
                  key={order.orderId}
                  initial={{ opacity: 0, x: -20 }}
                  animate={{ opacity: 1, x: 0 }}
                  transition={{ delay: 0.35 + index * 0.05 }}
                  className="border-b border-[#2C2416]/5 hover:bg-[#FAF7F2]/50 transition-colors"
                >
                  <td className="px-8 py-6 text-[#2C2416] font-sans">{order.orderId}</td>
                  <td className="px-8 py-6 text-[#2C2416]">{order.customer}</td>
                  <td className="px-8 py-6 text-[#6B5D4F] font-mono text-sm">{formatDate(order.date)}</td>
                  <td className="px-8 py-6 text-[#2C2416] font-sans">{order.billId}</td>
                  <td className="px-8 py-6">
                    <span className="text-[#7A9B76] font-sans">${order.total.toFixed(2)}</span>
                  </td>
                  <td className="px-8 py-6">
                    <Button
                      onClick={() => handleDeleteOrder(order.orderId)}
                      size="sm"
                      className="bg-[#B85C50] hover:bg-[#A04B40] text-white"
                    >
                      <Trash2 className="w-4 h-4 mr-1" />
                      Delete
                    </Button>
                  </td>
                </motion.tr>
              ))}
            </tbody>
          </table>
        </div>
      </motion.div>
    </div>
  );
}
