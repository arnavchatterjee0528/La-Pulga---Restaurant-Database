import { useState } from 'react';
import { motion } from 'motion/react';
import { UtensilsCrossed, Plus, Save, Trash2, Search, X } from 'lucide-react';
import { Input } from './ui/input';
import { Button } from './ui/button';

interface MenuItem {
  id: number;
  name: string;
  price: number;
}

export default function MenuPage() {
  const [menuItems, setMenuItems] = useState<MenuItem[]>([
    { id: 23, name: 'Brownie', price: 3.49 },
    { id: 10, name: 'Cheese burger', price: 5.00 },
    { id: 24, name: 'Cheesecake', price: 5.49 },
    { id: 26, name: 'Chicken Biryani', price: 6.00 },
    { id: 25, name: 'Chicken Burger', price: 9.99 },
    { id: 27, name: 'Chicken Nuggets', price: 5.99 },
    { id: 28, name: 'Chilli Chicken', price: 5.00 },
  ]);

  const [searchTerm, setSearchTerm] = useState('');
  const [newItem, setNewItem] = useState({ name: '', price: '' });
  const [editingPrices, setEditingPrices] = useState<{ [key: number]: string }>({});

  const filteredItems = menuItems.filter(item =>
    item.name.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const handleAddItem = () => {
    if (newItem.name.trim() && newItem.price) {
      const newId = Math.max(...menuItems.map(m => m.id), 0) + 1;
      setMenuItems([...menuItems, {
        id: newId,
        name: newItem.name,
        price: parseFloat(newItem.price)
      }]);
      setNewItem({ name: '', price: '' });
    }
  };

  const handleUpdatePrice = (id: number) => {
    if (editingPrices[id]) {
      setMenuItems(menuItems.map(item =>
        item.id === id ? { ...item, price: parseFloat(editingPrices[id]) } : item
      ));
      const newPrices = { ...editingPrices };
      delete newPrices[id];
      setEditingPrices(newPrices);
    }
  };

  const handleDelete = (id: number) => {
    setMenuItems(menuItems.filter(item => item.id !== id));
  };

  const startEditPrice = (item: MenuItem) => {
    setEditingPrices({ ...editingPrices, [item.id]: item.price.toString() });
  };

  return (
    <div className="space-y-8">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center gap-4"
      >
        <div className="w-16 h-16 bg-gradient-to-br from-[#7A9B76] to-[#6B8B67] rounded-2xl flex items-center justify-center shadow-lg">
          <UtensilsCrossed className="w-8 h-8 text-white" />
        </div>
        <div>
          <h1 className="text-5xl text-[#2C2416]">Menu</h1>
          <p className="text-[#6B5D4F] mt-1">Curate your culinary offerings</p>
        </div>
      </motion.div>

      {/* Search / Filter Card */}
      <motion.div
        initial={{ opacity: 0, y: 30 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="bg-white rounded-2xl shadow-lg border border-[#2C2416]/10 overflow-hidden"
      >
        <div className="p-8">
          <label className="block text-[#6B5D4F] mb-3">Search / Filter</label>
          <div className="relative">
            <Search className="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-[#6B5D4F]" />
            <Input
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              placeholder="Type part of a dish name..."
              className="pl-12 pr-12 bg-[#FAF7F2] border-[#2C2416]/20 focus:border-[#7A9B76] transition-colors"
            />
            {searchTerm && (
              <button
                onClick={() => setSearchTerm('')}
                className="absolute right-4 top-1/2 -translate-y-1/2 text-[#6B5D4F] hover:text-[#C17A4F] transition-colors"
              >
                <X className="w-5 h-5" />
              </button>
            )}
          </div>
          <p className="text-sm text-[#6B5D4F] mt-3 italic">
            Server-side filter uses SQL LIKE parameter bindings.
          </p>
        </div>
      </motion.div>

      {/* Add Menu Item Card */}
      <motion.div
        initial={{ opacity: 0, y: 30 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
        className="bg-white rounded-2xl shadow-lg border border-[#2C2416]/10 overflow-hidden"
      >
        <div className="bg-gradient-to-r from-[#7A9B76]/10 to-[#C17A4F]/10 px-8 py-5 border-b border-[#2C2416]/10">
          <div className="flex items-center gap-3">
            <Plus className="w-5 h-5 text-[#7A9B76]" />
            <h2 className="text-2xl text-[#2C2416]">Add Menu Item</h2>
          </div>
        </div>

        <div className="p-8">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-[#6B5D4F] mb-2">Item Name</label>
              <Input
                value={newItem.name}
                onChange={(e) => setNewItem({ ...newItem, name: e.target.value })}
                placeholder="e.g., Margherita Pizza"
                className="bg-[#FAF7F2] border-[#2C2416]/20 focus:border-[#7A9B76] transition-colors"
              />
            </div>

            <div>
              <label className="block text-[#6B5D4F] mb-2">Price</label>
              <div className="relative">
                <span className="absolute left-4 top-1/2 -translate-y-1/2 text-[#6B5D4F]">$</span>
                <Input
                  type="number"
                  step="0.01"
                  value={newItem.price}
                  onChange={(e) => setNewItem({ ...newItem, price: e.target.value })}
                  placeholder="0.00"
                  className="pl-8 bg-[#FAF7F2] border-[#2C2416]/20 focus:border-[#7A9B76] transition-colors"
                />
              </div>
            </div>
          </div>

          <Button
            onClick={handleAddItem}
            className="mt-6 bg-gradient-to-r from-[#7A9B76] to-[#6B8B67] hover:from-[#6B8B67] hover:to-[#5C7C58] text-white shadow-md hover:shadow-lg transition-all"
          >
            <Plus className="w-4 h-4 mr-2" />
            Add to Menu
          </Button>
        </div>
      </motion.div>

      {/* Menu Items Table */}
      <motion.div
        initial={{ opacity: 0, y: 30 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.3 }}
        className="bg-white rounded-2xl shadow-lg border border-[#2C2416]/10 overflow-hidden"
      >
        <div className="bg-gradient-to-r from-[#C17A4F]/10 to-[#D4A574]/10 px-8 py-5 border-b border-[#2C2416]/10">
          <h2 className="text-2xl text-[#2C2416]">Menu Items</h2>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-[#2C2416]/10 bg-[#FAF7F2]/50">
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">ID</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Item Name</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Price</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Update Price</th>
                <th className="px-8 py-4 text-left text-[#6B5D4F] font-sans text-sm">Delete</th>
              </tr>
            </thead>
            <tbody>
              {filteredItems.map((item, index) => (
                <motion.tr
                  key={item.id}
                  initial={{ opacity: 0, x: -20 }}
                  animate={{ opacity: 1, x: 0 }}
                  transition={{ delay: 0.35 + index * 0.05 }}
                  className="border-b border-[#2C2416]/5 hover:bg-[#FAF7F2]/50 transition-colors"
                >
                  <td className="px-8 py-6 text-[#2C2416] font-sans">{item.id}</td>
                  <td className="px-8 py-6 text-[#2C2416]">{item.name}</td>
                  <td className="px-8 py-6">
                    {editingPrices[item.id] !== undefined ? (
                      <div className="relative w-32">
                        <span className="absolute left-3 top-1/2 -translate-y-1/2 text-[#6B5D4F]">$</span>
                        <Input
                          type="number"
                          step="0.01"
                          value={editingPrices[item.id]}
                          onChange={(e) => setEditingPrices({
                            ...editingPrices,
                            [item.id]: e.target.value
                          })}
                          className="pl-7 bg-white border-[#7A9B76]/30"
                        />
                      </div>
                    ) : (
                      <span className="text-[#7A9B76] font-sans">${item.price.toFixed(2)}</span>
                    )}
                  </td>
                  <td className="px-8 py-6">
                    {editingPrices[item.id] !== undefined ? (
                      <Button
                        onClick={() => handleUpdatePrice(item.id)}
                        size="sm"
                        className="bg-[#7A9B76] hover:bg-[#6B8B67] text-white"
                      >
                        <Save className="w-4 h-4 mr-1" />
                        Save
                      </Button>
                    ) : (
                      <Button
                        onClick={() => startEditPrice(item)}
                        size="sm"
                        variant="outline"
                        className="border-[#7A9B76] text-[#7A9B76] hover:bg-[#7A9B76] hover:text-white"
                      >
                        Update
                      </Button>
                    )}
                  </td>
                  <td className="px-8 py-6">
                    <Button
                      onClick={() => handleDelete(item.id)}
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

          {filteredItems.length === 0 && (
            <div className="text-center py-12 text-[#6B5D4F]">
              No menu items found matching "{searchTerm}"
            </div>
          )}
        </div>
      </motion.div>
    </div>
  );
}
