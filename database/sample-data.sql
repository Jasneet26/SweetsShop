-- =====================================================
-- SWEET SHOP SAMPLE DATA
-- Run this after schema.sql to populate test data
-- =====================================================

-- =====================================================
-- SAMPLE USERS
-- Note: Passwords are BCrypt encoded. All passwords = "password123"
-- =====================================================

-- Admin User (password: admin123)
-- BCrypt hash for "admin123"
INSERT INTO users (username, email, password, full_name, role, is_active)
VALUES (
    'admin',
    'admin@sweetshop.com',
    '$2a$10$TKh8H1.PfQx37YgCzwiKb.KjNyWgaHb9cbcoQgdIVFlYg7B77UdFm',
    'System Administrator',
    'ADMIN',
    TRUE
) ON CONFLICT (username) DO NOTHING;

-- Regular User (password: password123)
-- BCrypt hash for "password123"
INSERT INTO users (username, email, password, full_name, role, is_active)
VALUES (
    'john_doe',
    'john@example.com',
    '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
    'John Doe',
    'USER',
    TRUE
) ON CONFLICT (username) DO NOTHING;

-- Another Regular User
INSERT INTO users (username, email, password, full_name, role, is_active)
VALUES (
    'jane_smith',
    'jane@example.com',
    '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
    'Jane Smith',
    'USER',
    TRUE
) ON CONFLICT (username) DO NOTHING;

-- =====================================================
-- SAMPLE SWEETS
-- =====================================================

-- Chocolates Category
INSERT INTO sweets (name, category, price, quantity, description, image_url, is_available)
VALUES 
(
    'Dark Chocolate Truffle',
    'Chocolate',
    299.00,
    100,
    'Rich and creamy dark chocolate truffle with a smooth ganache center',
    'https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400',
    TRUE
),
(
    'Milk Chocolate Bar',
    'Chocolate',
    149.00,
    150,
    'Classic milk chocolate bar made with premium cocoa',
    'https://images.unsplash.com/photo-1606312619070-d48b4c652a52?w=400',
    TRUE
),
(
    'White Chocolate Hearts',
    'Chocolate',
    249.00,
    80,
    'Delicate white chocolate hearts perfect for gifting',
    'https://images.unsplash.com/photo-1582176604856-e824b4736522?w=400',
    TRUE
),
(
    'Hazelnut Praline',
    'Chocolate',
    349.00,
    60,
    'Crunchy hazelnut praline coated in Belgian chocolate',
    'https://images.unsplash.com/photo-1511381939415-e44015466834?w=400',
    TRUE
);

-- Indian Traditional Sweets Category
INSERT INTO sweets (name, category, price, quantity, description, image_url, is_available)
VALUES 
(
    'Kaju Katli',
    'Traditional',
    450.00,
    100,
    'Premium cashew fudge with silver leaf coating - a royal Indian delicacy',
    'https://images.unsplash.com/photo-1666190095767-53d193ca5a91?w=400',
    TRUE
),
(
    'Gulab Jamun',
    'Traditional',
    180.00,
    200,
    'Soft milk dumplings soaked in rose-flavored sugar syrup',
    'https://images.unsplash.com/photo-1666190095748-a9c2873b69f1?w=400',
    TRUE
),
(
    'Rasgulla',
    'Traditional',
    160.00,
    180,
    'Soft and spongy cottage cheese balls in light sugar syrup',
    'https://images.unsplash.com/photo-1601303516367-71bbc727aa8c?w=400',
    TRUE
),
(
    'Jalebi',
    'Traditional',
    120.00,
    250,
    'Crispy deep-fried spirals soaked in saffron sugar syrup',
    'https://images.unsplash.com/photo-1589119908995-c6837fa14848?w=400',
    TRUE
),
(
    'Laddu (Besan)',
    'Traditional',
    220.00,
    150,
    'Traditional gram flour balls with cardamom and dry fruits',
    'https://images.unsplash.com/photo-1598301257982-0cf014dabbcd?w=400',
    TRUE
),
(
    'Barfi Assortment',
    'Traditional',
    280.00,
    100,
    'Assorted milk-based fudge with pistachio, almond, and rose flavors',
    'https://images.unsplash.com/photo-1590080876351-941da357a7a3?w=400',
    TRUE
),
(
    'Mysore Pak',
    'Traditional',
    320.00,
    80,
    'Melt-in-mouth ghee-based sweet from Karnataka',
    'https://images.unsplash.com/photo-1519676867240-f03562e64548?w=400',
    TRUE
),
(
    'Peda',
    'Traditional',
    200.00,
    120,
    'Soft milk-based sweet flavored with cardamom and saffron',
    'https://images.unsplash.com/photo-1548741487-18d363dc4469?w=400',
    TRUE
),
(
    'Soan Papdi',
    'Traditional',
    180.00,
    150,
    'Flaky and crispy sweet with a melt-in-mouth texture',
    'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400',
    TRUE
),
(
    'Motichoor Laddu',
    'Traditional',
    240.00,
    130,
    'Tiny gram flour pearls bound together with sugar syrup',
    'https://images.unsplash.com/photo-1598301257982-0cf014dabbcd?w=400',
    TRUE
);

-- Candy Category
INSERT INTO sweets (name, category, price, quantity, description, image_url, is_available)
VALUES 
(
    'Rainbow Gummy Bears',
    'Candy',
    99.00,
    200,
    'Colorful fruit-flavored gummy bears in assorted flavors',
    'https://images.unsplash.com/photo-1582058091505-f87a2e55a40f?w=400',
    TRUE
),
(
    'Sour Patch Kids',
    'Candy',
    89.00,
    180,
    'First they are sour, then they are sweet!',
    'https://images.unsplash.com/photo-1575224300306-1b8da36134ec?w=400',
    TRUE
),
(
    'Lollipop Assortment',
    'Candy',
    49.00,
    250,
    'Classic lollipops in cherry, grape, and orange flavors',
    'https://images.unsplash.com/photo-1587049352847-f1920a92a82c?w=400',
    TRUE
),
(
    'Jelly Beans Mix',
    'Candy',
    129.00,
    120,
    '40 flavors of premium jelly beans',
    'https://images.unsplash.com/photo-1600359756098-8bc52195bbaf?w=400',
    TRUE
),
(
    'Fruit Chews',
    'Candy',
    79.00,
    200,
    'Soft and chewy fruit-flavored candies',
    'https://images.unsplash.com/photo-1581798269146-6a1a36c7e8c2?w=400',
    TRUE
);

-- Premium Category
INSERT INTO sweets (name, category, price, quantity, description, image_url, is_available)
VALUES 
(
    'Artisan Caramels',
    'Premium',
    399.00,
    50,
    'Hand-crafted sea salt caramels in a gift box',
    'https://images.unsplash.com/photo-1548741487-18d363dc4469?w=400',
    TRUE
),
(
    'French Macarons Box',
    'Premium',
    549.00,
    40,
    'Assorted French macarons - 6 pieces per box',
    'https://images.unsplash.com/photo-1558326567-98ae2405596b?w=400',
    TRUE
),
(
    'Turkish Delight',
    'Premium',
    349.00,
    60,
    'Rose-flavored Turkish delight dusted with powdered sugar',
    'https://images.unsplash.com/photo-1590080876351-941da357a7a3?w=400',
    TRUE
),
(
    'Belgian Praline Collection',
    'Premium',
    699.00,
    30,
    'Luxury assortment of 12 Belgian chocolate pralines',
    'https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400',
    TRUE
),
(
    'Dry Fruit Mithai Box',
    'Premium',
    799.00,
    40,
    'Premium dry fruit sweets with almonds, pistachios, and cashews',
    'https://images.unsplash.com/photo-1548741487-18d363dc4469?w=400',
    TRUE
),
(
    'Royal Kaju Roll',
    'Premium',
    550.00,
    50,
    'Premium cashew rolls with silver coating and pistachio',
    'https://images.unsplash.com/photo-1666190095767-53d193ca5a91?w=400',
    TRUE
);

-- Regional Specialties
INSERT INTO sweets (name, category, price, quantity, description, image_url, is_available)
VALUES 
(
    'Sandesh (Bengali)',
    'Traditional',
    190.00,
    100,
    'Delicate Bengali cottage cheese sweet with exotic flavors',
    'https://images.unsplash.com/photo-1601303516367-71bbc727aa8c?w=400',
    TRUE
),
(
    'Ghevar (Rajasthani)',
    'Traditional',
    280.00,
    60,
    'Honeycomb-shaped Rajasthani sweet soaked in syrup',
    'https://images.unsplash.com/photo-1589119908995-c6837fa14848?w=400',
    TRUE
),
(
    'Kheer Kadam',
    'Traditional',
    260.00,
    70,
    'Cottage cheese ball coated with thickened milk and khoya',
    'https://images.unsplash.com/photo-1666190095748-a9c2873b69f1?w=400',
    TRUE
),
(
    'Patisa',
    'Traditional',
    150.00,
    120,
    'Flaky sweet made with gram flour and sugar',
    'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400',
    TRUE
),
(
    'Coconut Burfi',
    'Traditional',
    180.00,
    90,
    'Sweet coconut fudge with cardamom flavor',
    'https://images.unsplash.com/photo-1590080876351-941da357a7a3?w=400',
    TRUE
);

-- Out of stock item (for testing)
INSERT INTO sweets (name, category, price, quantity, description, image_url, is_available)
VALUES 
(
    'Limited Edition Truffles',
    'Premium',
    899.00,
    0,
    'Seasonal limited edition truffles - Currently out of stock',
    'https://images.unsplash.com/photo-1511381939415-e44015466834?w=400',
    TRUE
);

-- =====================================================
-- SAMPLE PURCHASES (Optional test data)
-- =====================================================

-- Note: Uncomment these after users and sweets are created
-- The IDs may need to be adjusted based on actual inserted data

/*
INSERT INTO purchases (user_id, sweet_id, quantity, unit_price, total_price)
VALUES 
(2, 1, 2, 5.99, 11.98),
(2, 5, 3, 2.99, 8.97),
(3, 2, 1, 3.49, 3.49),
(3, 9, 2, 2.99, 5.98);
*/

-- =====================================================
-- VERIFY DATA
-- =====================================================
SELECT 'Users created: ' || COUNT(*) FROM users;
SELECT 'Sweets created: ' || COUNT(*) FROM sweets;
SELECT 'Purchases created: ' || COUNT(*) FROM purchases;
