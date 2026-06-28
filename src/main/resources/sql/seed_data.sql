USE nutribite_db;

-- ============================================================
-- SEED DATA: Admin Account
-- Password: Admin@123
-- ============================================================
INSERT INTO admin (username, password_hash, email, full_name) VALUES
('admin', '$2a$12$VVKsapTgkoFTP.4WmiDy5eSgIug.dhDYKjkMaO7Q9MFh8iAZd2eBm', 'admin@nutribite.com', 'NutriBite Admin')
ON DUPLICATE KEY UPDATE username=username;

-- ============================================================
-- SEED DATA: Food Items
-- ============================================================
INSERT INTO food (name, description, price, category, calories, protein_g, carbs_g, fat_g, bmi_suitable, image_path) VALUES
('Greek Salad Bowl',
 'Fresh cucumber, ripe tomatoes, kalamata olives, creamy feta cheese tossed in extra virgin olive oil and oregano dressing.',
 149.00, 'Salads & Greens', 220, 8.50, 18.00, 12.00, 'Normal,Overweight,Obese', 'food/greek_salad.png'),

('Grilled Chicken Protein Bowl',
 'Lean grilled chicken breast served over fluffy quinoa with steamed broccoli and a rich tahini drizzle.',
 279.00, 'Protein Bowls', 450, 42.00, 35.00, 10.00, 'Underweight,Normal', 'food/chicken_bowl.png'),

('Tomato Basil Soup',
 'Rich, creamy tomato soup with fresh basil leaves, a hint of garlic, and low-fat cream. Served warm.',
 129.00, 'Soups & Broths', 180, 6.00, 22.00, 5.00, 'Overweight,Obese', 'food/tomato_soup.png'),

('Green Detox Smoothie',
 'Refreshing blend of baby spinach, ripe banana, crisp apple, fresh ginger, and hydrating coconut water.',
 119.00, 'Smoothies & Juices', 160, 3.00, 35.00, 1.00, 'Underweight,Normal,Overweight', 'food/green_smoothie.png'),

('Oatmeal Banana Bowl',
 'Steel-cut oats with fresh banana slices, raw honey, chia seeds, and creamy almond milk. A wholesome start.',
 179.00, 'Whole Grain Meals', 380, 12.00, 68.00, 7.00, 'Underweight,Normal', 'food/oatmeal_bowl.png'),

('Veggie Hummus Wrap',
 'Whole wheat tortilla stuffed with roasted seasonal vegetables, creamy hummus, and crunchy sprouts.',
 199.00, 'Low-Calorie Snacks', 310, 9.00, 48.00, 8.00, 'Overweight,Obese', 'food/hummus_wrap.png'),

('Egg White Scramble',
 'Six fluffy egg whites scrambled to perfection with colorful bell peppers, fresh spinach, and herbs.',
 229.00, 'High-Protein Meals', 200, 28.00, 8.00, 4.00, 'Underweight,Normal,Overweight', 'food/egg_scramble.png'),

('Red Lentil Detox Soup',
 'Protein-packed red lentil soup simmered with anti-inflammatory turmeric, cumin, and fresh coriander.',
 149.00, 'Detox Meals', 240, 14.00, 38.00, 3.00, 'Normal,Overweight,Obese', 'food/lentil_soup.png'),

('Avocado Toast',
 'Artisan whole-grain bread topped with smashed ripe avocado, cherry tomatoes, sunflower seeds, and chilli flakes.',
 189.00, 'Whole Grain Meals', 290, 7.00, 32.00, 15.00, 'Underweight,Normal', 'food/avocado_toast.png'),

('Mixed Berry Smoothie',
 'Vibrant blend of blueberries, strawberries, raspberries, and creamy Greek yogurt. Rich in antioxidants.',
 139.00, 'Smoothies & Juices', 200, 8.00, 38.00, 2.00, 'Underweight,Normal,Overweight', 'food/berry_smoothie.png'),

('Paneer Tikka Bowl',
 'Marinated low-fat paneer grilled with capsicum and onions, served with brown rice and mint chutney.',
 259.00, 'Protein Bowls', 420, 22.00, 45.00, 14.00, 'Underweight,Normal', 'food/paneer_bowl.png'),

('Watermelon Mint Cooler',
 'Fresh watermelon blended with cooling mint, lemon juice, and a pinch of black salt. Zero added sugar.',
 99.00, 'Smoothies & Juices', 90, 1.50, 21.00, 0.50, 'Normal,Overweight,Obese', 'food/watermelon_cooler.png'),

('Multigrain Energy Bar',
 'Homemade energy bar packed with oats, flaxseeds, almonds, dates, and dark chocolate chips. No preservatives.',
 89.00, 'Low-Calorie Snacks', 190, 5.00, 28.00, 7.00, 'Underweight,Normal,Overweight', 'food/energy_bar.png'),

('Turmeric Ginger Broth',
 'Healing golden broth with turmeric, ginger, garlic, black pepper, and a squeeze of lemon. Immunity booster.',
 109.00, 'Soups & Broths', 70, 2.00, 12.00, 1.00, 'Overweight,Obese', 'food/turmeric_broth.png'),

('Quinoa Power Salad',
 'Protein-rich quinoa tossed with roasted chickpeas, cherry tomatoes, cucumber, and lemon-tahini dressing.',
 219.00, 'Salads & Greens', 340, 13.00, 48.00, 9.00, 'Normal,Overweight', 'food/quinoa_salad.png');
