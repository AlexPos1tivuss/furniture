const API_BASE = '/api';

const app = {
    currentUser: null,
    cart: JSON.parse(localStorage.getItem('cart') || '[]'),

    async init() {
        this.initTheme();
        await this.checkAuth();
        this.initPage();
        this.updateCartCount();
    },

    initTheme() {
        const themeToggle = document.getElementById('themeToggle');
        const savedTheme = localStorage.getItem('theme') || 'light';
        document.documentElement.setAttribute('data-theme', savedTheme);
        
        if (themeToggle) {
            this.updateThemeIcon(savedTheme);
            themeToggle.addEventListener('click', () => this.toggleTheme());
        }
    },

    toggleTheme() {
        const current = document.documentElement.getAttribute('data-theme');
        const newTheme = current === 'dark' ? 'light' : 'dark';
        document.documentElement.setAttribute('data-theme', newTheme);
        localStorage.setItem('theme', newTheme);
        this.updateThemeIcon(newTheme);
    },

    updateThemeIcon(theme) {
        const toggle = document.getElementById('themeToggle');
        if (toggle) {
            if (theme === 'dark') {
                toggle.innerHTML = '<svg class="theme-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/><line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/></svg>';
            } else {
                toggle.innerHTML = '<svg class="theme-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>';
            }
        }
    },

    async checkAuth() {
        try {
            const response = await fetch(`${API_BASE}/auth/current`);
            const data = await response.json();
            
            if (data.authenticated) {
                this.currentUser = data.user;
                if (window.location.pathname.includes('login.html')) {
                    window.location.href = data.user.isAdmin ? 'admin.html' : 'shop.html';
                }
            } else {
                const protectedPages = ['shop.html', 'cart.html', 'profile.html', 'admin.html'];
                const currentPage = window.location.pathname.split('/').pop();
                if (protectedPages.includes(currentPage)) {
                    window.location.href = 'login.html';
                }
            }
        } catch (error) {
            console.error('Auth check failed:', error);
        }
    },

    initPage() {
        const page = window.location.pathname.split('/').pop();
        
        if (this.currentUser && this.currentUser.isAdmin) {
            const adminLink = document.getElementById('adminLink');
            if (adminLink) {
                adminLink.style.display = 'inline';
            }
        }
        
        if (page === 'login.html') {
            this.initLoginPage();
        } else if (page === 'shop.html') {
            this.initShopPage();
        } else if (page === 'cart.html') {
            this.initCartPage();
        } else if (page === 'profile.html') {
            this.initProfilePage();
        } else if (page === 'admin.html') {
            this.initAdminPage();
        }

        const logoutBtn = document.getElementById('logoutBtn');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', (e) => {
                e.preventDefault();
                this.logout();
            });
        }
    },

    initLoginPage() {
        const loginForm = document.getElementById('loginForm');
        const registerForm = document.getElementById('registerForm');
        const showRegister = document.getElementById('showRegister');
        const showLogin = document.getElementById('showLogin');
        const loginBox = loginForm.closest('.auth-box');
        const registerBox = document.getElementById('registerBox');

        loginForm.addEventListener('submit', (e) => this.handleLogin(e));
        registerForm.addEventListener('submit', (e) => this.handleRegister(e));

        showRegister.addEventListener('click', (e) => {
            e.preventDefault();
            loginBox.style.display = 'none';
            registerBox.style.display = 'block';
        });

        showLogin.addEventListener('click', (e) => {
            e.preventDefault();
            loginBox.style.display = 'block';
            registerBox.style.display = 'none';
        });
    },

    async handleLogin(e) {
        e.preventDefault();
        const form = e.target;
        const username = form.username.value;
        const password = form.password.value;

        try {
            const response = await fetch(`${API_BASE}/auth/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });

            const data = await response.json();
            const messageEl = document.getElementById('authMessage');

            if (data.success) {
                messageEl.className = 'auth-message success';
                messageEl.textContent = 'Вход выполнен успешно!';
                setTimeout(() => {
                    window.location.href = data.user.isAdmin ? 'admin.html' : 'shop.html';
                }, 500);
            } else {
                messageEl.className = 'auth-message error';
                messageEl.textContent = data.message;
            }
        } catch (error) {
            console.error('Login error:', error);
        }
    },

    async handleRegister(e) {
        e.preventDefault();
        const form = e.target;
        const userData = {
            username: form.username.value,
            password: form.password.value,
            email: form.email.value,
            fullName: form.fullName.value,
            phone: form.phone.value
        };

        try {
            const response = await fetch(`${API_BASE}/auth/register`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(userData)
            });

            const data = await response.json();
            const messageEl = document.getElementById('regMessage');

            if (data.success) {
                messageEl.className = 'auth-message success';
                messageEl.textContent = 'Регистрация успешна! Теперь вы можете войти.';
                form.reset();
            } else {
                messageEl.className = 'auth-message error';
                messageEl.textContent = data.message;
            }
        } catch (error) {
            console.error('Register error:', error);
        }
    },

    async logout() {
        try {
            await fetch(`${API_BASE}/auth/logout`, { method: 'POST' });
            window.location.href = 'index.html';
        } catch (error) {
            console.error('Logout error:', error);
        }
    },

    async initShopPage() {
        try {
            const response = await fetch(`${API_BASE}/products`);
            const products = await response.json();
            this.displayProducts(products);
        } catch (error) {
            console.error('Error loading products:', error);
        }
    },

    displayProducts(products) {
        const grid = document.getElementById('productsGrid');
        if (!grid) return;

        grid.innerHTML = products.map(product => `
            <div class="product-card fade-in">
                <img src="${product.imageUrl}" alt="${product.name}" class="product-image">
                <div class="product-info">
                    <h3 class="product-name">${product.name}</h3>
                    <p class="product-description">${product.description}</p>
                    <div class="product-price">${product.price.toFixed(2)} руб.</div>
                    <div class="product-stock">В наличии: ${product.quantity} шт.</div>
                    ${product.quantity > 0 ? 
                        `<button class="btn btn-primary btn-full" onclick="app.addToCart(${product.id}, '${product.name}', ${product.price}, '${product.imageUrl}')">
                            В корзину
                        </button>` : 
                        '<button class="btn btn-secondary btn-full" disabled>Нет в наличии</button>'
                    }
                </div>
            </div>
        `).join('');
    },

    addToCart(productId, productName, price, imageUrl) {
        const existing = this.cart.find(item => item.productId === productId);
        
        if (existing) {
            existing.quantity++;
        } else {
            this.cart.push({ productId, productName, price, imageUrl, quantity: 1 });
        }

        localStorage.setItem('cart', JSON.stringify(this.cart));
        this.updateCartCount();
        this.showNotification('Товар добавлен в корзину');
    },

    updateCartCount() {
        const countEl = document.getElementById('cartCount');
        if (countEl) {
            const totalItems = this.cart.reduce((sum, item) => sum + item.quantity, 0);
            countEl.textContent = totalItems;
        }
    },

    initCartPage() {
        this.displayCart();
        
        const checkoutBtn = document.getElementById('checkoutBtn');
        if (checkoutBtn) {
            checkoutBtn.addEventListener('click', () => this.checkout());
        }
    },

    displayCart() {
        const cartItemsEl = document.getElementById('cartItems');
        const cartTotalEl = document.getElementById('cartTotal');
        
        if (!cartItemsEl) return;

        if (this.cart.length === 0) {
            cartItemsEl.innerHTML = '<p>Корзина пуста</p>';
            cartTotalEl.textContent = '0.00 руб.';
            return;
        }

        let total = 0;
        
        cartItemsEl.innerHTML = this.cart.map((item, index) => {
            const subtotal = item.price * item.quantity;
            total += subtotal;
            
            return `
                <div class="cart-item">
                    <img src="${item.imageUrl}" alt="${item.productName}" class="cart-item-image">
                    <div class="cart-item-details">
                        <h3>${item.productName}</h3>
                        <p>${item.price.toFixed(2)} руб.</p>
                        <div class="cart-item-controls">
                            <button class="quantity-btn" onclick="app.updateCartQuantity(${index}, -1)">-</button>
                            <span>${item.quantity} шт.</span>
                            <button class="quantity-btn" onclick="app.updateCartQuantity(${index}, 1)">+</button>
                            <button class="btn btn-secondary" onclick="app.removeFromCart(${index})" style="margin-left: 1rem;">Удалить</button>
                        </div>
                        <p style="margin-top: 0.5rem;"><strong>Итого: ${subtotal.toFixed(2)} руб.</strong></p>
                    </div>
                </div>
            `;
        }).join('');

        cartTotalEl.textContent = `${total.toFixed(2)} руб.`;
    },

    updateCartQuantity(index, change) {
        this.cart[index].quantity += change;
        
        if (this.cart[index].quantity <= 0) {
            this.cart.splice(index, 1);
        }

        localStorage.setItem('cart', JSON.stringify(this.cart));
        this.updateCartCount();
        this.displayCart();
    },

    removeFromCart(index) {
        this.cart.splice(index, 1);
        localStorage.setItem('cart', JSON.stringify(this.cart));
        this.updateCartCount();
        this.displayCart();
    },

    async checkout() {
        if (this.cart.length === 0) {
            alert('Корзина пуста');
            return;
        }

        try {
            const response = await fetch(`${API_BASE}/orders`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ items: this.cart })
            });

            const data = await response.json();

            if (data.success) {
                this.cart = [];
                localStorage.removeItem('cart');
                this.updateCartCount();
                alert(`Заказ успешно оформлен! Номер заказа: ${data.orderId}`);
                window.location.href = 'profile.html';
            } else {
                alert(data.message);
            }
        } catch (error) {
            console.error('Checkout error:', error);
            alert('Ошибка оформления заказа');
        }
    },

    async initProfilePage() {
        if (!this.currentUser) return;

        const userInfoEl = document.getElementById('userInfo');
        if (userInfoEl) {
            userInfoEl.innerHTML = `
                <p><strong>Имя пользователя:</strong> ${this.currentUser.username}</p>
                <p><strong>Полное имя:</strong> ${this.currentUser.fullName}</p>
                <p><strong>Email:</strong> ${this.currentUser.email}</p>
                <p><strong>Телефон:</strong> ${this.currentUser.phone || 'Не указан'}</p>
            `;
        }

        try {
            const response = await fetch(`${API_BASE}/orders/my`);
            const orders = await response.json();
            this.displayOrders(orders);
        } catch (error) {
            console.error('Error loading orders:', error);
        }
    },

    displayOrders(orders, containerId = 'ordersContainer') {
        const container = document.getElementById(containerId);
        if (!container) return;

        if (orders.length === 0) {
            container.innerHTML = '<p>Заказов пока нет</p>';
            return;
        }

        container.innerHTML = orders.map(order => `
            <div class="order-card">
                <h3>Заказ #${order.id}</h3>
                <p><strong>Дата:</strong> ${new Date(order.orderDate).toLocaleString('ru-RU')}</p>
                <p><strong>Статус:</strong> ${order.status}</p>
                <p><strong>Сумма:</strong> ${order.totalAmount.toFixed(2)} руб.</p>
                <details>
                    <summary>Товары в заказе</summary>
                    <ul>
                        ${order.items.map(item => {
                            const subtotal = item.price * item.quantity;
                            return `<li>${item.productName} - ${item.quantity} шт. x ${item.price.toFixed(2)} руб. = ${subtotal.toFixed(2)} руб.</li>`;
                        }).join('')}
                    </ul>
                </details>
            </div>
        `).join('');
    },

    async initAdminPage() {
        if (!this.currentUser || !this.currentUser.isAdmin) {
            window.location.href = 'shop.html';
            return;
        }

        this.initAdminTabs();
        this.loadStatistics();
        this.loadAdminProducts();
        this.loadAllOrders();
        this.initProductModal();
        this.initCalculator();
    },

    initAdminTabs() {
        const tabs = document.querySelectorAll('.tab-btn');
        tabs.forEach(tab => {
            tab.addEventListener('click', () => {
                tabs.forEach(t => t.classList.remove('active'));
                tab.classList.add('active');

                const tabName = tab.getAttribute('data-tab');
                document.querySelectorAll('.tab-content').forEach(content => {
                    content.classList.remove('active');
                });
                document.getElementById(`${tabName}Tab`).classList.add('active');
            });
        });
    },

    async loadStatistics() {
        try {
            const response = await fetch(`${API_BASE}/orders/statistics`);
            const stats = await response.json();

            const statsGrid = document.getElementById('statsGrid');
            if (statsGrid) {
                statsGrid.innerHTML = `
                    <div class="stat-card">
                        <h3>Общая выручка</h3>
                        <div class="stat-value">${(stats.totalRevenue || 0).toFixed(2)} руб.</div>
                    </div>
                    <div class="stat-card">
                        <h3>Общие расходы</h3>
                        <div class="stat-value">${(stats.totalCost || 0).toFixed(2)} руб.</div>
                    </div>
                    <div class="stat-card">
                        <h3>Чистая прибыль</h3>
                        <div class="stat-value">${(stats.totalProfit || 0).toFixed(2)} руб.</div>
                    </div>
                    <div class="stat-card">
                        <h3>Количество заказов</h3>
                        <div class="stat-value">${stats.orderCount || 0}</div>
                    </div>
                `;
            }
        } catch (error) {
            console.error('Error loading statistics:', error);
        }
    },

    async loadAdminProducts() {
        try {
            const response = await fetch(`${API_BASE}/products`);
            const products = await response.json();

            const table = document.getElementById('productsTable');
            if (!table) return;

            table.innerHTML = `
                <table style="width: 100%; border-collapse: collapse;">
                    <thead>
                        <tr style="background: var(--bg-color);">
                            <th style="padding: 1rem; text-align: left;">Название</th>
                            <th style="padding: 1rem; text-align: left;">Цена</th>
                            <th style="padding: 1rem; text-align: left;">Себестоимость</th>
                            <th style="padding: 1rem; text-align: left;">Прибыль</th>
                            <th style="padding: 1rem; text-align: left;">Количество</th>
                            <th style="padding: 1rem; text-align: left;">Действия</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${products.map(product => {
                            const profit = product.price - product.cost;
                            return `
                            <tr style="border-bottom: 1px solid var(--border-color);">
                                <td style="padding: 1rem;">${product.name}</td>
                                <td style="padding: 1rem;">${product.price.toFixed(2)} руб.</td>
                                <td style="padding: 1rem;">${product.cost.toFixed(2)} руб.</td>
                                <td style="padding: 1rem; color: var(--success-color);">${profit.toFixed(2)} руб.</td>
                                <td style="padding: 1rem;">${product.quantity} шт.</td>
                                <td style="padding: 1rem;">
                                    <button class="btn btn-primary" style="margin-right: 0.5rem; padding: 8px 16px;" onclick="app.editProduct(${product.id})">Изменить</button>
                                    <button class="btn btn-secondary" style="margin-right: 0.5rem; padding: 8px 16px;" onclick="app.restockProduct(${product.id})">Пополнить</button>
                                    <button class="btn btn-secondary" style="padding: 8px 16px;" onclick="app.deleteProduct(${product.id})">Удалить</button>
                                </td>
                            </tr>
                            `;
                        }).join('')}
                    </tbody>
                </table>
            `;
        } catch (error) {
            console.error('Error loading products:', error);
        }
    },

    async loadAllOrders() {
        try {
            const response = await fetch(`${API_BASE}/orders/all`);
            const orders = await response.json();
            this.displayOrders(orders, 'allOrders');
        } catch (error) {
            console.error('Error loading orders:', error);
        }
    },

    initProductModal() {
        const modal = document.getElementById('productModal');
        const addBtn = document.getElementById('addProductBtn');
        const closeBtn = modal.querySelector('.close');
        const cancelBtn = document.getElementById('cancelProductBtn');
        const form = document.getElementById('productForm');
        const fileInput = document.getElementById('productImageFile');

        addBtn.addEventListener('click', () => {
            this.resetProductForm();
            document.getElementById('modalTitle').textContent = 'Добавить товар';
            modal.style.display = 'block';
        });

        closeBtn.addEventListener('click', () => {
            modal.style.display = 'none';
        });

        cancelBtn.addEventListener('click', () => {
            modal.style.display = 'none';
        });

        window.addEventListener('click', (e) => {
            if (e.target === modal) {
                modal.style.display = 'none';
            }
        });

        fileInput.addEventListener('change', (e) => {
            this.previewImage(e.target.files[0]);
        });

        form.addEventListener('submit', (e) => this.saveProduct(e));
    },

    resetProductForm() {
        const form = document.getElementById('productForm');
        form.reset();
        document.getElementById('productId').value = '';
        document.getElementById('productImageUrl').value = '';
        document.getElementById('imagePreview').innerHTML = '';
    },

    previewImage(file) {
        const preview = document.getElementById('imagePreview');
        if (file && file.type.startsWith('image/')) {
            const reader = new FileReader();
            reader.onload = (e) => {
                preview.innerHTML = `<img src="${e.target.result}" alt="Превью" style="max-width: 200px; max-height: 200px; border-radius: 8px;">`;
            };
            reader.readAsDataURL(file);
        } else {
            preview.innerHTML = '';
        }
    },

    async editProduct(id) {
        try {
            const response = await fetch(`${API_BASE}/products/${id}`);
            const product = await response.json();

            document.getElementById('productId').value = product.id;
            document.getElementById('productName').value = product.name;
            document.getElementById('productDesc').value = product.description;
            document.getElementById('productPrice').value = product.price;
            document.getElementById('productCost').value = product.cost;
            document.getElementById('productQuantity').value = product.quantity;
            document.getElementById('productImageUrl').value = product.imageUrl;
            
            const preview = document.getElementById('imagePreview');
            preview.innerHTML = `<img src="${product.imageUrl}" alt="${product.name}" style="max-width: 200px; max-height: 200px; border-radius: 8px;">
                <p style="margin-top: 8px; font-size: 0.9rem; color: var(--text-secondary);">Текущее изображение</p>`;

            document.getElementById('modalTitle').textContent = 'Редактировать товар';
            document.getElementById('productModal').style.display = 'block';
        } catch (error) {
            console.error('Error loading product:', error);
        }
    },

    async saveProduct(e) {
        e.preventDefault();
        
        let imageUrl = document.getElementById('productImageUrl').value || 'images/default.png';
        
        const fileInput = document.getElementById('productImageFile');
        if (fileInput.files && fileInput.files[0]) {
            const formData = new FormData();
            formData.append('file', fileInput.files[0]);
            
            try {
                const uploadResponse = await fetch(`${API_BASE}/upload`, {
                    method: 'POST',
                    body: formData
                });
                
                const uploadData = await uploadResponse.json();
                
                if (uploadData.success) {
                    imageUrl = uploadData.imageUrl;
                } else {
                    alert('Ошибка загрузки изображения: ' + uploadData.message);
                    return;
                }
            } catch (error) {
                console.error('Error uploading file:', error);
                alert('Ошибка загрузки изображения');
                return;
            }
        }
        
        const product = {
            id: parseInt(document.getElementById('productId').value) || 0,
            name: document.getElementById('productName').value,
            description: document.getElementById('productDesc').value,
            price: parseFloat(document.getElementById('productPrice').value),
            cost: parseFloat(document.getElementById('productCost').value),
            quantity: parseInt(document.getElementById('productQuantity').value),
            imageUrl: imageUrl
        };

        const isNew = product.id === 0;
        const url = `${API_BASE}/products`;
        const method = isNew ? 'POST' : 'PUT';

        try {
            const response = await fetch(url, {
                method,
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(product)
            });

            const data = await response.json();

            if (data.success) {
                alert(data.message);
                document.getElementById('productModal').style.display = 'none';
                this.loadAdminProducts();
                this.loadStatistics();
            } else {
                alert(data.message);
            }
        } catch (error) {
            console.error('Error saving product:', error);
            alert('Ошибка сохранения товара');
        }
    },

    async restockProduct(id) {
        const quantity = prompt('Введите количество для пополнения:');
        if (!quantity) return;

        try {
            const response = await fetch(`${API_BASE}/admin/restock`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ productId: id, quantity: parseInt(quantity) })
            });

            const data = await response.json();
            alert(data.message);
            this.loadAdminProducts();
            this.loadStatistics();
        } catch (error) {
            console.error('Error restocking:', error);
        }
    },

    async deleteProduct(id) {
        if (!confirm('Вы уверены, что хотите удалить этот товар?')) return;

        try {
            const response = await fetch(`${API_BASE}/products/${id}`, {
                method: 'DELETE'
            });

            const data = await response.json();
            alert(data.message);
            this.loadAdminProducts();
        } catch (error) {
            console.error('Error deleting product:', error);
        }
    },

    initCalculator() {
        const form = document.getElementById('calculatorForm');
        form.addEventListener('submit', (e) => {
            e.preventDefault();

            const price = parseFloat(document.getElementById('calcPrice').value) || 0;
            const cost = parseFloat(document.getElementById('calcCost').value) || 0;
            const units = parseInt(document.getElementById('calcUnits').value) || 1;
            const shipping = parseFloat(document.getElementById('calcShipping').value) || 0;
            const taxPercent = parseFloat(document.getElementById('calcTax').value) || 0;
            const overhead = parseFloat(document.getElementById('calcOverhead').value) || 0;
            const discountPercent = parseFloat(document.getElementById('calcDiscount').value) || 0;

            const priceWithDiscount = price * (1 - discountPercent / 100);
            const revenue = priceWithDiscount * units;
            const totalCost = (cost * units) + shipping + overhead;
            const tax = revenue * (taxPercent / 100);
            const netRevenue = revenue - tax;
            const grossProfit = revenue - totalCost;
            const netProfit = netRevenue - totalCost;
            const profitPerUnit = units > 0 ? netProfit / units : 0;
            const grossMargin = revenue > 0 ? (grossProfit / revenue) * 100 : 0;
            const netMargin = revenue > 0 ? (netProfit / revenue) * 100 : 0;
            const roi = totalCost > 0 ? (netProfit / totalCost) * 100 : 0;
            const markup = cost > 0 ? ((price - cost) / cost) * 100 : 0;
            
            const fixedCosts = shipping + overhead;
            const contributionMarginPerUnit = priceWithDiscount - cost - (priceWithDiscount * taxPercent / 100);
            const breakEven = contributionMarginPerUnit > 0 ? Math.ceil(fixedCosts / contributionMarginPerUnit) : 0;

            document.getElementById('calcResults').innerHTML = `
                <div class="calc-results-grid">
                    <div class="calc-result-section">
                        <h3>Выручка и расходы</h3>
                        <div class="calc-result-item">
                            <span>Цена за единицу:</span>
                            <strong>${price.toFixed(2)} руб.</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>Цена с учетом скидки:</span>
                            <strong>${priceWithDiscount.toFixed(2)} руб.</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>Общая выручка:</span>
                            <strong class="highlight-revenue">${revenue.toFixed(2)} руб.</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>Налоги (${taxPercent}%):</span>
                            <strong>-${tax.toFixed(2)} руб.</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>Выручка после налогов:</span>
                            <strong>${netRevenue.toFixed(2)} руб.</strong>
                        </div>
                    </div>

                    <div class="calc-result-section">
                        <h3>Расходы</h3>
                        <div class="calc-result-item">
                            <span>Себестоимость (${units} шт.):</span>
                            <strong>${(cost * units).toFixed(2)} руб.</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>Доставка:</span>
                            <strong>${shipping.toFixed(2)} руб.</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>Накладные расходы:</span>
                            <strong>${overhead.toFixed(2)} руб.</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>Общие расходы:</span>
                            <strong class="highlight-cost">${totalCost.toFixed(2)} руб.</strong>
                        </div>
                    </div>

                    <div class="calc-result-section">
                        <h3>Прибыль</h3>
                        <div class="calc-result-item">
                            <span>Валовая прибыль:</span>
                            <strong class="${grossProfit >= 0 ? 'highlight-profit' : 'highlight-loss'}">${grossProfit.toFixed(2)} руб.</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>Чистая прибыль:</span>
                            <strong class="${netProfit >= 0 ? 'highlight-profit' : 'highlight-loss'}">${netProfit.toFixed(2)} руб.</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>Прибыль на единицу:</span>
                            <strong>${profitPerUnit.toFixed(2)} руб.</strong>
                        </div>
                    </div>

                    <div class="calc-result-section">
                        <h3>Показатели эффективности</h3>
                        <div class="calc-result-item">
                            <span>Валовая рентабельность:</span>
                            <strong>${grossMargin.toFixed(2)}%</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>Чистая рентабельность:</span>
                            <strong>${netMargin.toFixed(2)}%</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>ROI (окупаемость):</span>
                            <strong class="${roi >= 0 ? 'highlight-profit' : 'highlight-loss'}">${roi.toFixed(2)}%</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>Наценка:</span>
                            <strong>${markup.toFixed(2)}%</strong>
                        </div>
                        <div class="calc-result-item">
                            <span>Точка безубыточности:</span>
                            <strong>${breakEven} шт.</strong>
                        </div>
                    </div>
                </div>
            `;
        });
    },

    showNotification(message) {
        const notification = document.createElement('div');
        notification.textContent = message;
        notification.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            background: var(--success-color);
            color: white;
            padding: 1rem 2rem;
            border-radius: 8px;
            box-shadow: var(--shadow);
            z-index: 1000;
            animation: fadeIn 0.3s ease-out;
        `;
        document.body.appendChild(notification);

        setTimeout(() => {
            notification.style.animation = 'fadeOut 0.3s ease-out';
            setTimeout(() => notification.remove(), 300);
        }, 2000);
    }
};

document.addEventListener('DOMContentLoaded', () => app.init());
