import { useState } from 'react';
import { motion } from 'motion/react';
import { UserPlus, Save, Trash2, Edit3, Users } from 'lucide-react';
import { Input } from './ui/input';
import { Button } from './ui/button';

interface Customer {
  id: number;
  name: string;
  phone: string;
}

export default function CustomersPage() {
  const [customers, setCustomers] = useState<Customer[]>([
    { id: 10, name: 'Arnav Chatterjee', phone: '8530618600' },
    { id: 12, name: 'messi', phone: '1010101010' },
    { id: 13, name: 'Nandu', phone: '7869007870' },
    { id: 15, name: 'Priya Maam', phone: '' },
  ]);

  const [newCustomer, setNewCustomer] = useState({ name: '', phone: '' });
  const [editingId, setEditingId] = useState<number | null>(null);
  const [editData, setEditData] = useState<{ [key: number]: Customer }>({});

  const handleAdd = () => {
    if (newCustomer.name.trim()) {
      const newId = Math.max(...customers.map(c => c.id), 0) + 1;
      setCustomers([...customers, { id: newId, ...newCustomer }]);
      setNewCustomer({ name: '', phone: '' });
    }
  };

  const handleUpdate = (id: number) => {
    if (editData[id]) {
      setCustomers(customers.map(c => c.id === id ? editData[id] : c));
      setEditingId(null);
      const newEditData = { ...editData };
      delete newEditData[id];
      setEditData(newEditData);
    }
  };

  const handleDelete = (id: number) => {
    setCustomers(customers.filter(c => c.id !== id));
  };

  const startEdit = (customer: Customer) => {
    setEditingId(customer.id);
    setEditData({ ...editData, [customer.id]: { ...customer } });
  };

  return (
    <div className="space-y-8">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center gap-4"
      >
        <div className="w-16 h-16 bg-gradient-to-br from-[#C17A4F] to-[#D4A574] rounded-2xl flex items-center justify-center shadow-lg">
          <Users className="w-8 h-8 text-white" />
        </div>
        <div>
          <h1 className="text-5xl text-[#2C2416]">Customers</h1>
          <p className="text-[#6B5D4F] mt-1">Manage your valued patrons</p>
        </div>
      </motion.div>

      {/* Add Customer Card */}
      <motion.div
        initial={{ opacity: 0, y: 30 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="bg-white rounded-2xl shadow-lg border border-[#2C2416]/10 overflow-hidden"
      >
        <div className="bg-gradient-to-r from-[#7A9B76]/10 to-[#C17A4F]/10 px-8 py-5 border-b border-[#2C2416]/10">
          <div className="flex items-center gap-3">
            <UserPlus className="w-5 h-5 text-[#C17A4F]" />
            <h2 className="text-2xl text-[#2C2416]">Add Customer</h2>
          </div>
        </div>

        <div className="p-8">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-[#6B5D4F] mb-2">Name</label>
              <Input
                value={newCustomer.name}
                onChange={(e) => setNewCustomer({ ...newCustomer, name: e.target.value })}
                placeholder="Enter customer name"
                className="bg-[#FAF7F2] border-[#2C2416]/20 focus:border-[#C17A4F] transition-colors"
              />
            </div>

            <div>
              <label className="block text-[#6B5D4F] mb-2">Phone</label>
              <Input
                value={newCustomer.phone}
                onChange={(e) => setNewCustomer({ ...newCustomer, phone: e.target.value })}
                placeholder="Enter phone number"
                className="bg-[#FAF7F2] border-[#2C2416]/20 focus:border-[#C17A4F] transition-colors"
              />
            </div>
          </div>

          <Button
            onClick={handleAdd}
            className="mt-6 bg-gradient-to-r from-[#7A9B76] to-[#6B8B67] hover:from-[#6B8B67] hover:to-[#5C7C58] text-white shadow-md hover:shadow-lg transition-all"
          >
            <UserPlus className="w-4 h-4 mr-2" />
            Add Customer
          </Button>
        </div>
      </motion.div>

      {/* All Customers Table */}
      <motion.div
        initial={{ opacity: 0, y: 30 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
        className="bg-white rounded-2xl shadow-lg border border-[#2C2416]/10 overflow-hidden"
      >
        <div className="bg-gradient-to-r from-[#C17A4F]/10 to-[#D4A574]/10 px-8 py-5 border-b border-[#2C2416]/10">
          <h2 className="text-2xl text-[#2C2416]">All Customers</h2>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-[#2C2416]/10 bg-[#FAF7F2]/50">
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">ID</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Name</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Phone</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Update</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Delete</th>
              </tr>
            </thead>
            <tbody>
              {customers.map((customer, index) => (
                <motion.tr
                  key={customer.id}
                  initial={{ opacity: 0, x: -20 }}
                  animate={{ opacity: 1, x: 0 }}
                  transition={{ delay: 0.3 + index * 0.05 }}
                  className="border-b border-[#2C2416]/5 hover:bg-[#FAF7F2]/50 transition-colors"
                >
                  <td className="px-8 py-6 text-[#2C2416] font-sans">{customer.id}</td>
                  <td className="px-8 py-6">
                    {editingId === customer.id ? (
                      <Input
                        value={editData[customer.id]?.name || ''}
                        onChange={(e) => setEditData({
                          ...editData,
                          [customer.id]: { ...editData[customer.id], name: e.target.value }
                        })}
                        className="bg-white border-[#C17A4F]/30"
                      />
                    ) : (
                      <span className="text-[#2C2416]">{customer.name}</span>
                    )}
                  </td>
                  <td className="px-8 py-6">
                    {editingId === customer.id ? (
                      <Input
                        value={editData[customer.id]?.phone || ''}
                        onChange={(e) => setEditData({
                          ...editData,
                          [customer.id]: { ...editData[customer.id], phone: e.target.value }
                        })}
                        className="bg-white border-[#C17A4F]/30"
                      />
                    ) : (
                      <span className="text-[#6B5D4F]">{customer.phone}</span>
                    )}
                  </td>
                  <td className="px-8 py-6">
                    {editingId === customer.id ? (
                      <Button
                        onClick={() => handleUpdate(customer.id)}
                        size="sm"
                        className="bg-[#C17A4F] hover:bg-[#B06940] text-white"
                      >
                        <Save className="w-4 h-4 mr-1" />
                        Save
                      </Button>
                    ) : (
                      <Button
                        onClick={() => startEdit(customer)}
                        size="sm"
                        variant="outline"
                        className="border-[#C17A4F] text-[#C17A4F] hover:bg-[#C17A4F] hover:text-white"
                      >
                        <Edit3 className="w-4 h-4 mr-1" />
                        Update
                      </Button>
                    )}
                  </td>
                  <td className="px-8 py-6">
                    <Button
                      onClick={() => handleDelete(customer.id)}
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
