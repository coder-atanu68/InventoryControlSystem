'use strict';

const api = '/api';
const data = { products: [], categories: [], suppliers: [], transactions: [], reportTransactions: [] };
let messageTimer;
let stockSubmitting = false;

async function request(path, options = {}) {
  let response;
  try {
    response = await fetch(api + path, {
      headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
      ...options
    });
  } catch (error) {
    throw new Error('Could not connect to the application server. Check your connection and try again.');
  }
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.message || `Request failed (${response.status}).`);
  }
  return response.status === 204 ? null : response.json();
}

function message(text, error = false) {
  const box = document.getElementById('message');
  box.textContent = text;
  box.classList.toggle('error', error);
  box.style.display = 'block';
  clearTimeout(messageTimer);
  messageTimer = setTimeout(() => { box.style.display = 'none'; }, 4000);
}

function esc(value) {
  return String(value ?? '').replace(/[&<>"']/g, character => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[character]));
}

function emptyRow(columns, text) {
  return `<tr><td colspan="${columns}">${esc(text)}</td></tr>`;
}

function showPage(id) {
  document.querySelectorAll('.page').forEach(section => section.classList.add('hidden'));
  const page = document.getElementById(id);
  if (!page) return;
  page.classList.remove('hidden');
  document.querySelectorAll('[data-page]').forEach(button => {
    button.classList.toggle('active', button.dataset.page === id);
  });

  const loaders = {
    dashboard: loadDashboard,
    products: async () => { await loadProductChoices(); await loadProducts(); },
    categories: loadCategories,
    suppliers: loadSuppliers,
    stock: loadStockChoices,
    inventory: loadInventory,
    history: loadHistory,
    reports: loadReports
  };
  if (loaders[id]) loaders[id]();
}

document.querySelectorAll('[data-page]').forEach(button => {
  button.addEventListener('click', () => showPage(button.dataset.page));
});

function formObject(formId) {
  return Object.fromEntries(new FormData(document.getElementById(formId)).entries());
}

function resetForm(formId) {
  const form = document.getElementById(formId);
  form.reset();
  const hiddenId = form.querySelector('[name="id"]');
  if (hiddenId) hiddenId.value = '';
  if (formId === 'productForm') form.elements.quantity.readOnly = false;
}

function setSelect(id, items, label, placeholder = 'Not specified') {
  const select = document.getElementById(id);
  const current = select.value;
  select.innerHTML = `<option value="">${esc(placeholder)}</option>` + items
    .map(item => `<option value="${item.id}">${esc(label(item))}</option>`).join('');
  select.value = current;
}

function csvCell(value) {
  let text = String(value ?? '');
  // Prevent spreadsheet formula execution when CSV is opened in Excel/LibreOffice.
  if (/^[\s]*[=+@\-]/.test(text)) text = "'" + text;
  return `"${text.replace(/"/g, '""')}"`;
}

function downloadCsv(filename, rows) {
  const csv = '\uFEFF' + rows.map(row => row.map(csvCell).join(',')).join('\r\n');
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = filename;
  document.body.appendChild(link);
  link.click();
  link.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}

async function loadCategories() {
  try {
    data.categories = await request('/categories');
    document.getElementById('categoriesBody').innerHTML = data.categories.length
      ? data.categories.map(category => `<tr><td>${esc(category.name)}</td><td>${esc(category.description)}</td><td><button type="button" onclick="editCategory(${category.id})">Edit</button><button type="button" class="danger" onclick="removeRecord('categories',${category.id},refreshCategoryDependents)">Delete</button></td></tr>`).join('')
      : emptyRow(3, 'No categories have been added.');
    setSelect('productCategory', data.categories, item => item.name);
  } catch (error) { message(error.message, true); }
}

async function loadSuppliers() {
  try {
    data.suppliers = await request('/suppliers');
    document.getElementById('suppliersBody').innerHTML = data.suppliers.length
      ? data.suppliers.map(supplier => `<tr><td>${esc(supplier.name)}</td><td>${esc(supplier.contactPerson)}</td><td>${esc(supplier.phone)}</td><td>${esc(supplier.email)}</td><td><button type="button" onclick="editSupplier(${supplier.id})">Edit</button><button type="button" class="danger" onclick="removeRecord('suppliers',${supplier.id},refreshSupplierDependents)">Delete</button></td></tr>`).join('')
      : emptyRow(5, 'No suppliers have been added.');
    setSelect('productSupplier', data.suppliers, item => item.name);
  } catch (error) { message(error.message, true); }
}

async function loadProductChoices() {
  await Promise.all([loadCategories(), loadSuppliers()]);
}

async function loadProducts() {
  try {
    const search = document.getElementById('productSearch').value;
    data.products = await request('/products?search=' + encodeURIComponent(search));
    document.getElementById('productsBody').innerHTML = data.products.length
      ? data.products.map(product => `<tr><td>${esc(product.sku)}</td><td>${esc(product.name)}</td><td>${Number(product.unitPrice).toFixed(2)}</td><td>${product.quantity}</td><td>${product.minimumStock}</td><td><button type="button" onclick="editProduct(${product.id})">Edit</button><button type="button" class="danger" onclick="removeRecord('products',${product.id},refreshProductDependents)">Delete</button></td></tr>`).join('')
      : emptyRow(6, 'No matching products found.');
  } catch (error) { message(error.message, true); }
}

async function loadStockChoices() {
  try {
    data.products = await request('/products');
    setSelect('stockProduct', data.products,
      product => `${product.sku} - ${product.name} (available: ${product.quantity})`, 'Select a product');
    setCurrentTransactionDate();
  } catch (error) { message(error.message, true); }
}

function setCurrentTransactionDate() {
  const input = document.getElementById('transactionDate');
  if (input.value) return;
  const now = new Date();
  const local = new Date(now.getTime() - now.getTimezoneOffset() * 60000);
  input.value = local.toISOString().slice(0, 16);
}

async function loadDashboard() {
  try {
    const summary = await request('/dashboard');
    document.getElementById('productCount').textContent = summary.productCount;
    document.getElementById('availableUnits').textContent = summary.availableUnits;
    document.getElementById('lowStockCount').textContent = summary.lowStockCount;
    const products = summary.lowStockProducts || [];
    document.getElementById('dashboardLowStock').innerHTML = products.length
      ? `<table><thead><tr><th>SKU</th><th>Product</th><th>Available</th><th>Minimum</th></tr></thead><tbody>${products.map(product => `<tr><td>${esc(product.sku)}</td><td>${esc(product.name)}</td><td class="low">${product.quantity}</td><td>${product.minimumStock}</td></tr>`).join('')}</tbody></table>`
      : '<p class="hint">No low-stock products at the moment.</p>';
  } catch (error) { message('Dashboard unavailable: ' + error.message, true); }
}

async function loadInventory() {
  try {
    const search = document.getElementById('inventorySearch').value;
    const products = await request('/inventory?search=' + encodeURIComponent(search));
    document.getElementById('inventoryBody').innerHTML = products.length
      ? products.map(product => `<tr><td>${esc(product.sku)}</td><td>${esc(product.name)}</td><td>${Number(product.unitPrice).toFixed(2)}</td><td>${product.quantity}</td><td>${product.minimumStock}</td><td class="${product.quantity <= product.minimumStock ? 'low' : 'ok'}">${product.quantity <= product.minimumStock ? 'LOW STOCK' : 'OK'}</td></tr>`).join('')
      : emptyRow(6, 'No matching inventory records found.');
  } catch (error) { message(error.message, true); }
}

async function loadHistory() {
  try {
    const [products, transactions] = await Promise.all([request('/products'), request('/stock/transactions')]);
    data.products = products;
    data.transactions = transactions;
    renderTransactions('historyBody', transactions);
  } catch (error) { message(error.message, true); }
}

function renderTransactions(targetId, transactions) {
  const productNames = Object.fromEntries(data.products.map(product => [product.id, product.name]));
  document.getElementById(targetId).innerHTML = transactions.length
    ? transactions.map(transaction => `<tr><td>${esc(formatDate(transaction.transactionDate))}</td><td>${esc(productNames[transaction.productId] || `Product #${transaction.productId}`)}</td><td class="${transaction.transactionType === 'IN' ? 'ok' : 'low'}">${esc(transaction.transactionType)}</td><td>${transaction.quantity}</td><td>${esc(transaction.notes)}</td></tr>`).join('')
    : emptyRow(5, 'No stock transactions have been recorded.');
}

function formatDate(value) {
  if (!value) return '';
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString();
}

async function removeRecord(type, id, after) {
  if (!confirm('Delete this record?')) return;
  try {
    await request('/' + type + '/' + id, { method: 'DELETE' });
    const formMap = { categories: 'categoryForm', suppliers: 'supplierForm', products: 'productForm' };
    const formId = formMap[type];
    if (formId) {
      const form = document.getElementById(formId);
      if (form && form.elements.id && form.elements.id.value === String(id)) {
        resetForm(formId);
      }
    }
    message('Record deleted.');
    await after();
  } catch (error) { message(error.message, true); }
}

async function refreshCategoryDependents() {
  await Promise.all([loadCategories(), loadProducts()]);
}

async function refreshSupplierDependents() {
  await Promise.all([loadSuppliers(), loadProducts()]);
}

async function refreshProductDependents() {
  await Promise.all([loadProducts(), loadStockChoices(), loadHistory(), loadDashboard()]);
}

function ensurePageVisible(id) {
  const page = document.getElementById(id);
  if (page && page.classList.contains('hidden')) showPage(id);
}

function editCategory(id) {
  const category = data.categories.find(item => item.id === id);
  if (!category) return;
  const form = document.getElementById('categoryForm').elements;
  form.id.value = category.id;
  form.name.value = category.name;
  form.description.value = category.description || '';
  ensurePageVisible('categories');
  form.name.focus();
}

function editSupplier(id) {
  const supplier = data.suppliers.find(item => item.id === id);
  if (!supplier) return;
  const form = document.getElementById('supplierForm').elements;
  for (const key of ['id', 'name', 'contactPerson', 'phone', 'email', 'address']) {
    if (form[key]) form[key].value = supplier[key] ?? '';
  }
  ensurePageVisible('suppliers');
  form.name.focus();
}

function editProduct(id) {
  const product = data.products.find(item => item.id === id);
  if (!product) return;
  const form = document.getElementById('productForm').elements;
  for (const key of ['id', 'sku', 'name', 'categoryId', 'supplierId', 'unitPrice', 'quantity', 'minimumStock']) {
    if (form[key]) form[key].value = product[key] ?? '';
  }
  // Do not allow users to silently edit quantity; all changes must be auditable stock movements.
  form.quantity.readOnly = true;
  ensurePageVisible('products');
  form.sku.focus();
}

async function save(type, formId, after) {
  try {
    const form = formObject(formId);
    const id = form.id;
    delete form.id;
    if ('categoryId' in form) form.categoryId = form.categoryId ? Number(form.categoryId) : null;
    if ('supplierId' in form) form.supplierId = form.supplierId ? Number(form.supplierId) : null;
    for (const field of ['unitPrice', 'quantity', 'minimumStock']) {
      if (field in form) form[field] = Number(form[field]);
    }
    await request('/' + type + (id ? '/' + id : ''), {
      method: id ? 'PUT' : 'POST',
      body: JSON.stringify(form)
    });
    message(id ? 'Record updated successfully.' : 'Record created successfully.');
    resetForm(formId);
    await after();
  } catch (error) { message(error.message, true); }
}

document.getElementById('categoryForm').addEventListener('submit', event => {
  event.preventDefault();
  save('categories', 'categoryForm', refreshCategoryDependents);
});
document.getElementById('supplierForm').addEventListener('submit', event => {
  event.preventDefault();
  save('suppliers', 'supplierForm', refreshSupplierDependents);
});
document.getElementById('productForm').addEventListener('submit', event => {
  event.preventDefault();
  save('products', 'productForm', refreshProductDependents);
});

async function recordStock(direction) {
  if (stockSubmitting) return;
  const stockForm = document.getElementById('stockForm');
  const buttons = [...stockForm.querySelectorAll('button')];
  stockSubmitting = true;
  buttons.forEach(button => { button.disabled = true; });
  try {
    const form = formObject('stockForm');
    const productId = Number(form.productId);
    const quantity = Number(form.quantity);
    if (!productId || !Number.isInteger(quantity) || quantity <= 0) {
      throw new Error('Select a product and enter a positive whole-number quantity.');
    }
    await request('/stock/' + direction, {
      method: 'POST',
      body: JSON.stringify({
        productId,
        quantity,
        transactionDate: form.transactionDate || null,
        notes: form.notes
      })
    });
    message(direction === 'in' ? 'Stock inward recorded successfully.' : 'Stock outward recorded successfully.');
    stockForm.reset();
    setCurrentTransactionDate();
    await Promise.all([loadStockChoices(), loadHistory(), loadDashboard()]);
  } catch (error) {
    message(error.message, true);
  } finally {
    stockSubmitting = false;
    buttons.forEach(button => { button.disabled = false; });
  }
}

async function loadReports() {
  try {
    const summary = await request('/reports/summary');
    data.products = await request('/products');
    data.transactions = await request('/stock/transactions');
    document.getElementById('reportValue').textContent = Number(summary.inventoryValue).toLocaleString(undefined, { style: 'currency', currency: 'INR' });
    document.getElementById('reportInQty').textContent = summary.stockInQuantity;
    document.getElementById('reportOutQty').textContent = summary.stockOutQuantity;
    document.getElementById('reportInCount').textContent = summary.stockInTransactions;
    document.getElementById('reportOutCount').textContent = summary.stockOutTransactions;
    document.getElementById('reportLowStock').textContent = summary.lowStockCount;
    await loadReportTransactions();
  } catch (error) { message('Reports unavailable: ' + error.message, true); }
}

async function loadReportTransactions() {
  try {
    if (!data.transactions.length) data.transactions = await request('/stock/transactions');
    if (!data.products.length) data.products = await request('/products');
    const from = document.getElementById('reportFrom').value;
    const to = document.getElementById('reportTo').value;
    if (from && to && from > to) throw new Error('The start date must not be later than the end date.');
    data.reportTransactions = data.transactions.filter(transaction => {
      const date = String(transaction.transactionDate || '').slice(0, 10);
      return (!from || date >= from) && (!to || date <= to);
    });
    renderTransactions('reportTransactionsBody', data.reportTransactions);
  } catch (error) { message(error.message, true); }
}

function clearReportDates() {
  document.getElementById('reportFrom').value = '';
  document.getElementById('reportTo').value = '';
  loadReportTransactions();
}

async function exportInventoryCsv() {
  try {
    const products = await request('/inventory');
    const rows = [['SKU', 'Product', 'Category ID', 'Supplier ID', 'Unit Price', 'Quantity', 'Minimum Stock', 'Status']];
    products.forEach(product => rows.push([
      product.sku, product.name, product.categoryId ?? '', product.supplierId ?? '',
      product.unitPrice, product.quantity, product.minimumStock,
      product.quantity <= product.minimumStock ? 'LOW STOCK' : 'OK'
    ]));
    downloadCsv('inventory-report.csv', rows);
    message('Inventory CSV downloaded.');
  } catch (error) { message(error.message, true); }
}

async function exportTransactionsCsv() {
  try {
    data.transactions = await request('/stock/transactions');
    data.products = await request('/products');
    const from = document.getElementById('reportFrom').value;
    const to = document.getElementById('reportTo').value;
    if (from && to && from > to) throw new Error('The start date must not be later than the end date.');
    await loadReportTransactions();
    const productNames = Object.fromEntries(data.products.map(product => [product.id, product.name]));
    const rows = [['Date', 'Product', 'Product ID', 'Type', 'Quantity', 'Notes']];
    data.reportTransactions.forEach(transaction => rows.push([
      transaction.transactionDate, productNames[transaction.productId] || '', transaction.productId,
      transaction.transactionType, transaction.quantity, transaction.notes
    ]));
    downloadCsv('stock-transaction-report.csv', rows);
    message('Transaction CSV downloaded.');
  } catch (error) { message(error.message, true); }
}

document.getElementById('productSearch').addEventListener('keydown', event => {
  if (event.key === 'Enter') {
    event.preventDefault();
    loadProducts();
  }
});

document.getElementById('inventorySearch').addEventListener('keydown', event => {
  if (event.key === 'Enter') {
    event.preventDefault();
    loadInventory();
  }
});

// Load the dashboard as soon as the document is ready.
showPage('dashboard');
