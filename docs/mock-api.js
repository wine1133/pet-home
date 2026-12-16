/* GitHub Pages 静态演示：用内存数据模拟后端接口，刷新页面即恢复初始数据 */
(function () {
  if (!window.axios) return;
  const now = () => {
    const d = new Date(), p = n => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${p(d.getMonth()+1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`;
  };
  const today = offset => { const d = new Date(Date.now() + (offset||0)*86400000), p = n => String(n).padStart(2,'0'); return `${d.getFullYear()}-${p(d.getMonth()+1)}-${p(d.getDate())}`; };
  const nextId = arr => arr.length ? Math.max(...arr.map(x => Number(x.id) || 0)) + 1 : 1;

  const state = {
    admins: [
      { id: 1, username: 'admin', nickname: '超级管理员', role: 'SUPER_ADMIN', status: 1, createTime: '2026-12-16 15:39:58' },
      { id: 2, username: 'manager', nickname: '运营管理员', role: 'ADMIN', status: 1, createTime: '2026-12-16 15:39:58' }
    ],
    users: [
      { id: 1, username: 'zhangsan', nickname: '橘子汽水', phone: '13800000001', avatar: '', balance: 268, status: 1, createTime: '2026-12-16 15:39:58' },
      { id: 2, username: 'lisi', nickname: '晚风与猫', phone: '13800000002', avatar: '', balance: 520, status: 1, createTime: '2026-12-16 15:39:58' },
      { id: 3, username: 'wangwu', nickname: '小满', phone: '13800000003', avatar: '', balance: 86.5, status: 1, createTime: '2026-12-16 15:39:58' }
    ],
    pets: [
      { id: 1, name: '奶糖', category: 'DOG', breed: '柯基', age: '1岁', gender: '妹妹', image: './assets/pets/dog-1.jpg', healthStatus: '已驱虫 / 已绝育', personality: '亲人、贪吃、喜欢散步', description: '圆滚滚的小短腿，见到人就摇尾巴，适合有陪伴时间的家庭。', status: 'AVAILABLE', source: 'PLATFORM', createTime: '2026-12-16 15:39:58' },
      { id: 2, name: '豆包', category: 'DOG', breed: '中华田园犬', age: '8个月', gender: '弟弟', image: './assets/pets/dog-2.jpg', healthStatus: '已驱虫 / 待绝育', personality: '活泼、聪明、适应力强', description: '被救助后恢复良好，学习指令很快，适合新手家庭。', status: 'ADOPTED', source: 'RESCUED', createTime: '2026-12-16 15:39:58' },
      { id: 3, name: '云朵', category: 'CAT', breed: '英短蓝白', age: '2岁', gender: '妹妹', image: './assets/pets/cat-1.jpg', healthStatus: '已免疫 / 已绝育', personality: '安静、粘人、爱晒太阳', description: '性格温顺，会使用猫砂盆，喜欢在窗边看风景。', status: 'AVAILABLE', source: 'PLATFORM', createTime: '2026-12-16 15:39:58' },
      { id: 4, name: '芝麻', category: 'CAT', breed: '狸花猫', age: '1岁半', gender: '弟弟', image: './assets/pets/cat-2.jpg', healthStatus: '已驱虫 / 已免疫', personality: '好奇、机灵、爱玩逗猫棒', description: '精力充沛但很亲人，适合愿意陪玩的家庭。', status: 'AVAILABLE', source: 'RESCUED', createTime: '2026-12-16 15:39:58' },
      { id: 5, name: '雪球', category: 'CAT', breed: '布偶混血', age: '3岁', gender: '妹妹', image: './assets/pets/cat-3.jpg', healthStatus: '已免疫 / 已绝育', personality: '温柔、慢热、喜欢安静', description: '适应期稍长，熟悉后会主动靠近，适合安静稳定的环境。', status: 'AVAILABLE', source: 'PLATFORM', createTime: '2026-12-16 15:39:58' },
      { id: 6, name: '可乐', category: 'DOG', breed: '边牧混血', age: '2岁', gender: '弟弟', image: './assets/pets/dog-3.jpg', healthStatus: '已驱虫 / 已绝育', personality: '聪明、活跃、喜欢互动', description: '需要一定运动量，适合有时间散步和互动的家庭。', status: 'AVAILABLE', source: 'RESCUED', createTime: '2026-12-16 15:39:58' }
    ],
    rooms: [
      { id: 1, roomNo: 'A101', roomType: '阳光单间', pricePerDay: 68, image: './assets/products/room-1.svg', description: '落地窗、独立活动区、每日清洁', status: 'FREE', createTime: '2026-12-16 15:39:58' },
      { id: 2, roomNo: 'A102', roomType: '阳光单间', pricePerDay: 68, image: './assets/products/room-1.svg', description: '落地窗、独立活动区、每日清洁', status: 'OCCUPIED', createTime: '2026-12-16 15:39:58' },
      { id: 3, roomNo: 'B201', roomType: '猫咪主题房', pricePerDay: 58, image: './assets/products/room-2.svg', description: '猫爬架、安静区域、独立猫砂区', status: 'FREE', createTime: '2026-12-16 15:39:58' },
      { id: 4, roomNo: 'B202', roomType: '猫咪主题房', pricePerDay: 58, image: './assets/products/room-2.svg', description: '猫爬架、安静区域、独立猫砂区', status: 'MAINTENANCE', createTime: '2026-12-16 15:39:58' },
      { id: 5, roomNo: 'C301', roomType: '家庭套房', pricePerDay: 128, image: './assets/products/room-3.svg', description: '大空间、双人陪护位、监控查看', status: 'FREE', createTime: '2026-12-16 15:39:58' }
    ],
    products: [
      { id: 1, name: '鲜肉全价犬粮 2kg', category: '狗狗主食', price: 89, stock: 48, image: './assets/products/food-dog.svg', description: '高蛋白配方，适合成犬日常食用。', status: 'ON_SALE', createTime: '2026-12-16 15:39:58' },
      { id: 2, name: '低敏猫粮 1.8kg', category: '猫咪主食', price: 109, stock: 36, image: './assets/products/food-cat.svg', description: '温和配方，添加鱼油与益生元。', status: 'ON_SALE', createTime: '2026-12-16 15:39:58' },
      { id: 3, name: '宠物除虱喷雾', category: '清洁护理', price: 45, stock: 72, image: './assets/products/spray.svg', description: '植物配方，外出回家后日常护理。', status: 'ON_SALE', createTime: '2026-12-16 15:39:58' },
      { id: 4, name: '耐用磨牙玩具', category: '玩具互动', price: 29.9, stock: 120, image: './assets/products/toy.svg', description: '天然橡胶材质，适合中小型犬。', status: 'ON_SALE', createTime: '2026-12-16 15:39:58' },
      { id: 5, name: '猫咪逗猫棒套装', category: '玩具互动', price: 19.9, stock: 98, image: './assets/products/cat-toy.svg', description: '可替换羽毛头，满足猫咪追逐天性。', status: 'ON_SALE', createTime: '2026-12-16 15:39:58' },
      { id: 6, name: '出行航空箱', category: '出行用品', price: 159, stock: 22, image: './assets/products/carrier.svg', description: '加厚材质，透气安全，适合短途出行。', status: 'ON_SALE', createTime: '2026-12-16 15:39:58' }
    ],
    announcements: [
      { id: 1, title: '周末领养开放日', content: '本周六 10:00—17:00 举办领养开放日，欢迎提前预约到访。', publisher: '宠物之家', status: 'PUBLISHED', createTime: '2026-12-16 15:39:58' },
      { id: 2, title: '秋季驱虫提醒', content: '换季期间请按时为宠物进行体内外驱虫，如有异常及时联系医生。', publisher: '宠物之家', status: 'PUBLISHED', createTime: '2026-12-16 15:39:58' },
      { id: 3, title: '寄养房间预约说明', content: '节假日房间紧张，建议提前 3 天提交寄养申请。', publisher: '宠物之家', status: 'PUBLISHED', createTime: '2026-12-16 15:39:58' }
    ],
    adoptions: [
      { id: 1, userId: 1, userName: '橘子汽水', petId: 2, petName: '豆包', petImage: './assets/pets/dog-2.jpg', petBreed: '中华田园犬', reason: '家里有院子，希望给它一个稳定的家。', status: 'APPROVED', auditRemark: '资料完整，回访通过。', auditTime: '2026-12-16 15:39:58', createTime: '2026-12-16 15:39:58' }
    ],
    fosterings: [
      { id: 1, userId: 2, userName: '晚风与猫', petName: '团子', petType: 'CAT', roomId: 2, roomNo: 'A102', startDate: today(-1), endDate: today(2), notes: '自带猫粮和常用玩具', status: 'BOARDING', createTime: '2026-12-16 15:39:58' }
    ],
    orders: [
      { id: 1, orderNo: 'PH202612160001', userId: 3, userName: '小满', productId: 1, productName: '鲜肉全价犬粮 2kg', productImage: './assets/products/food-dog.svg', quantity: 1, totalAmount: 89, receiverName: '小满', receiverPhone: '13800000003', receiverAddress: '山东省济南市历下区泉城路 18 号', status: 'SHIPPED', createTime: '2026-12-16 15:39:58', shipTime: '2026-12-16 15:39:58', receiveTime: null }
    ],
    strays: [
      { id: 1, userId: 3, userName: '小满', title: '小区门口发现一只小猫', location: '和平路 21 号小区东门', description: '看起来没有主人，精神尚可，暂时在花坛边。', image: './assets/pets/cat-2.jpg', contact: '13800000003', status: 'PENDING', resultRemark: '', rescuedPetId: null, createTime: '2026-12-16 15:39:58', processTime: null }
    ]
  };

  const parseBody = c => { let b = c && c.data; if (typeof b === 'string') { try { b = JSON.parse(b); } catch (_) { b = {}; } } return b || {}; };
  const tokenInfo = c => {
    let h = (c && c.headers) || {}, a = h.Authorization || h.authorization || '';
    if (a && typeof a.get === 'function') a = a.get('Authorization');
    const t = String(a).replace(/^Bearer\s+/i, '');
    const parts = t.split(':');
    if (parts[0] === 'mock' && parts.length === 3) return { role: parts[1], id: Number(parts[2]) };
    return null;
  };
  const me = c => { const t = tokenInfo(c); if (!t) return null; return t.role === 'ADMIN' ? state.admins.find(x => x.id === t.id) : state.users.find(x => x.id === t.id); };
  const response = (code, message, data) => Promise.resolve({ data: { code, message, data: data === undefined ? null : data }, status: 200, statusText: 'OK', headers: {}, config: {} });
  const ok = (data, message) => response(0, message || 'success', data);
  const fail = (message, code) => response(code || 400, message || '操作失败', null);
  const pageStats = () => ({
    petCount: state.pets.length,
    availablePetCount: state.pets.filter(p => p.status === 'AVAILABLE').length,
    userCount: state.users.length,
    pendingAdoptionCount: state.adoptions.filter(a => a.status === 'PENDING').length,
    fosteringCount: state.fosterings.filter(f => f.status === 'PENDING' || f.status === 'BOARDING').length,
    pendingOrderCount: state.orders.filter(o => o.status === 'PENDING_SHIPMENT').length,
    pendingStrayCount: state.strays.filter(s => s.status === 'PENDING').length,
    productCount: state.products.length,
    orderCount: state.orders.length
  });
  const userById = id => state.users.find(u => u.id === Number(id));
  const petById = id => state.pets.find(p => p.id === Number(id));
  const roomById = id => state.rooms.find(r => r.id === Number(id));
  const productById = id => state.products.find(p => p.id === Number(id));
  const withFosterNames = f => { const r = roomById(f.roomId); return Object.assign({}, f, { userName: (userById(f.userId) || {}).nickname || '', roomNo: r ? r.roomNo : '' }); };

  function handle(method, path, body, config) {
    const params = (config && config.params) || {};
    const token = tokenInfo(config);
    const role = token && token.role;

    /* ---------- 公共 / 认证 ---------- */
    if (method === 'GET' && path === '/api/public/overview') {
      return ok({ stats: pageStats(), pets: state.pets.filter(p => p.status === 'AVAILABLE'), products: state.products.filter(p => p.status === 'ON_SALE'), rooms: state.rooms.filter(r => r.status === 'FREE'), announcements: state.announcements.filter(a => a.status === 'PUBLISHED') });
    }
    if (method === 'GET' && path === '/api/public/pets') return ok(state.pets.filter(p => p.status === 'AVAILABLE'));
    if (method === 'GET' && path === '/api/public/products') return ok(state.products.filter(p => p.status === 'ON_SALE'));
    if (method === 'GET' && path === '/api/public/rooms') return ok(state.rooms);
    if (method === 'GET' && path === '/api/public/announcements') return ok(state.announcements.filter(a => a.status === 'PUBLISHED'));
    if (method === 'POST' && path === '/api/auth/login') {
      const isAdmin = String(body.role).toUpperCase() === 'ADMIN';
      const list = isAdmin ? state.admins : state.users;
      const acc = list.find(x => x.username === String(body.username || '').trim());
      if (!acc || String(body.password || '') !== '123456') return fail('用户名或密码错误');
      return ok({ token: 'mock:' + (isAdmin ? 'ADMIN' : 'USER') + ':' + acc.id, user: Object.assign({}, acc), role: isAdmin ? 'ADMIN' : 'USER' });
    }
    if (method === 'POST' && path === '/api/auth/register') {
      if (String(body.username || '').trim().length < 3) return fail('用户名至少 3 个字符');
      if (String(body.password || '').length < 6) return fail('密码至少 6 位');
      if (state.users.some(u => u.username === String(body.username).trim())) return fail('用户名已存在');
      const u = { id: nextId(state.users), username: String(body.username).trim(), nickname: String(body.nickname || body.username).trim(), phone: String(body.phone || ''), avatar: '', balance: 50, status: 1, createTime: now() };
      state.users.push(u);
      return ok({ token: 'mock:USER:' + u.id, user: Object.assign({}, u), role: 'USER' }, '注册成功');
    }
    if (method === 'GET' && path === '/api/auth/profile') { const u = me(config); return u ? ok(Object.assign({}, u)) : fail('请先登录', 401); }
    if (method === 'PUT' && path === '/api/auth/password') return ok(null, '密码已修改');
    if (method === 'PUT' && path === '/api/user/profile') {
      const u = me(config); if (!u) return fail('请先登录', 401);
      if (body.nickname) u.nickname = String(body.nickname).trim();
      if (body.phone !== undefined) u.phone = String(body.phone).trim();
      if (body.avatar) u.avatar = String(body.avatar).trim();
      return ok(Object.assign({}, u), '资料已更新');
    }

    /* ---------- 用户端 ---------- */
    if (path.startsWith('/api/user/')) {
      const u = me(config); if (!u || role !== 'USER') return fail('请以普通用户身份登录', 401);
      if (method === 'GET' && path === '/api/user/adoptions') return ok(state.adoptions.filter(a => a.userId === u.id));
      if (method === 'POST' && path === '/api/user/adoptions') {
        const pet = petById(body.petId); if (!pet) return fail('宠物不存在');
        if (pet.status !== 'AVAILABLE') return fail('这只宠物当前不可领养');
        if (state.adoptions.some(a => a.userId === u.id && a.petId === pet.id && a.status === 'PENDING')) return fail('你已提交过这只宠物的领养申请');
        state.adoptions.push({ id: nextId(state.adoptions), userId: u.id, userName: u.nickname, petId: pet.id, petName: pet.name, petImage: pet.image, petBreed: pet.breed, reason: String(body.reason || ''), status: 'PENDING', auditRemark: '', auditTime: null, createTime: now() });
        pet.status = 'ADOPTING';
        return ok(null, '领养申请已提交');
      }
      let m = path.match(/^\/api\/user\/adoptions\/(\d+)\/return$/);
      if (m && method === 'POST') {
        const a = state.adoptions.find(x => x.id === Number(m[1]) && x.userId === u.id);
        if (!a || a.status !== 'APPROVED') return fail('当前领养状态不能归还');
        a.status = 'RETURNED'; a.auditRemark = '用户主动归还平台'; const p = petById(a.petId); if (p) p.status = 'AVAILABLE'; return ok(null, '已归还平台');
      }
      if (method === 'GET' && path === '/api/user/fosterings') return ok(state.fosterings.filter(f => f.userId === u.id).map(withFosterNames));
      if (method === 'POST' && path === '/api/user/fosterings') {
        if (!body.petName || !body.startDate || !body.endDate) return fail('请完整填写寄养信息');
        state.fosterings.push({ id: nextId(state.fosterings), userId: u.id, petName: String(body.petName), petType: String(body.petType || 'CAT'), roomId: null, startDate: String(body.startDate), endDate: String(body.endDate), notes: String(body.notes || ''), status: 'PENDING', createTime: now() });
        return ok(null, '寄养申请已提交');
      }
      m = path.match(/^\/api\/user\/fosterings\/(\d+)\/cancel$/);
      if (m && method === 'POST') {
        const f = state.fosterings.find(x => x.id === Number(m[1]) && x.userId === u.id); if (!f || f.status !== 'PENDING') return fail('当前状态不能取消');
        f.status = 'CANCELLED'; return ok(null, '已取消');
      }
      if (method === 'GET' && path === '/api/user/orders') return ok(state.orders.filter(o => o.userId === u.id));
      if (method === 'POST' && path === '/api/user/orders') {
        const p = productById(body.productId); const qty = Number(body.quantity) || 1;
        if (!p || p.status !== 'ON_SALE') return fail('商品已下架或不存在');
        if (p.stock < qty) return fail('商品库存不足');
        const total = Number((Number(p.price) * qty).toFixed(2));
        if (Number(u.balance) < total) return fail('余额不足，请先到个人中心充值');
        if (!body.receiverName || !body.receiverPhone || !body.receiverAddress) return fail('请填写收货信息');
        u.balance = Number((Number(u.balance) - total).toFixed(2)); p.stock -= qty;
        const o = { id: nextId(state.orders), orderNo: 'PH' + Date.now(), userId: u.id, userName: u.nickname, productId: p.id, productName: p.name, productImage: p.image, quantity: qty, totalAmount: total, receiverName: body.receiverName, receiverPhone: body.receiverPhone, receiverAddress: body.receiverAddress, status: 'PENDING_SHIPMENT', createTime: now(), shipTime: null, receiveTime: null };
        state.orders.push(o); return ok(o, '下单成功');
      }
      m = path.match(/^\/api\/user\/orders\/(\d+)\/receive$/);
      if (m && method === 'POST') {
        const o = state.orders.find(x => x.id === Number(m[1]) && x.userId === u.id); if (!o || o.status !== 'SHIPPED') return fail('订单状态不可确认收货');
        o.status = 'RECEIVED'; o.receiveTime = now(); return ok(null, '确认收货');
      }
      if (method === 'GET' && path === '/api/user/stray-reports') return ok(state.strays.filter(s => s.userId === u.id));
      if (method === 'POST' && path === '/api/user/stray-reports') {
        if (!body.title || !body.location) return fail('请填写上报标题和地点');
        state.strays.push({ id: nextId(state.strays), userId: u.id, userName: u.nickname, title: String(body.title), location: String(body.location), description: String(body.description || ''), image: String(body.image || ''), contact: String(body.contact || ''), status: 'PENDING', resultRemark: '', rescuedPetId: null, createTime: now(), processTime: null });
        return ok(null, '上报成功');
      }
      if (method === 'POST' && path === '/api/user/recharge') {
        const amount = Number(body.amount); if (!(amount > 0)) return fail('充值金额必须大于 0');
        u.balance = Number((Number(u.balance) + amount).toFixed(2)); return ok(Object.assign({}, u), '充值成功');
      }
    }

    /* ---------- 管理员端 ---------- */
    if (path.startsWith('/api/admin/')) {
      if (role !== 'ADMIN') return fail('需要管理员权限', 403);
      if (method === 'GET' && path === '/api/admin/dashboard') return ok(pageStats());
      if (method === 'GET' && path === '/api/admin/pets') return ok(state.pets.filter(p => (!params.status || p.status === params.status) && (!params.keyword || (p.name + p.breed + p.personality).includes(params.keyword))));
      if (method === 'POST' && path === '/api/admin/pets') {
        const id = body.id ? Number(body.id) : null;
        if (id) { const p = petById(id); if (!p) return fail('宠物不存在'); Object.assign(p, body, { id }); }
        else state.pets.push({ id: nextId(state.pets), name: body.name || '待命名', category: body.category || 'DOG', breed: body.breed || '', age: body.age || '', gender: body.gender || '', image: body.image || './assets/pets/dog-1.jpg', healthStatus: body.healthStatus || '', personality: body.personality || '', description: body.description || '', status: body.status || 'AVAILABLE', source: body.source || 'PLATFORM', createTime: now() });
        return ok(null, '宠物信息已保存');
      }
      let m = path.match(/^\/api\/admin\/pets\/(\d+)$/); if (m && method === 'DELETE') { state.pets = state.pets.filter(p => p.id !== Number(m[1])); return ok(null, '已删除'); }
      if (method === 'GET' && path === '/api/admin/rooms') return ok(state.rooms);
      if (method === 'POST' && path === '/api/admin/rooms') { const id = body.id ? Number(body.id) : null; if (id) { const r = roomById(id); if (!r) return fail('房间不存在'); Object.assign(r, body, { id }); } else state.rooms.push({ id: nextId(state.rooms), roomNo: body.roomNo || '新房', roomType: body.roomType || '标准间', pricePerDay: Number(body.pricePerDay) || 0, image: body.image || './assets/products/room-1.svg', description: body.description || '', status: body.status || 'FREE', createTime: now() }); return ok(null, '房间已保存'); }
      m = path.match(/^\/api\/admin\/rooms\/(\d+)$/); if (m && method === 'DELETE') { state.rooms = state.rooms.filter(r => r.id !== Number(m[1])); return ok(null, '已删除'); }
      if (method === 'GET' && path === '/api/admin/adoptions') return ok(state.adoptions.filter(a => !params.status || a.status === params.status));
      m = path.match(/^\/api\/admin\/adoptions\/(\d+)\/audit$/); if (m && method === 'POST') { const a = state.adoptions.find(x => x.id === Number(m[1])); if (!a || a.status !== 'PENDING') return fail('该申请已处理'); const approved = body.approved === true || body.approved === 'true'; a.status = approved ? 'APPROVED' : 'REJECTED'; a.auditRemark = body.remark || ''; a.auditTime = now(); const p = petById(a.petId); if (p) p.status = approved ? 'ADOPTED' : 'AVAILABLE'; return ok(null, '已审核'); }
      if (method === 'GET' && path === '/api/admin/fosterings') return ok(state.fosterings.filter(f => !params.status || f.status === params.status).map(withFosterNames));
      m = path.match(/^\/api\/admin\/fosterings\/(\d+)\/assign$/); if (m && method === 'POST') { const f = state.fosterings.find(x => x.id === Number(m[1])); const r = roomById(body.roomId); if (!f || f.status !== 'PENDING') return fail('该寄养申请当前不能分配房间'); if (!r || r.status !== 'FREE') return fail('该房间当前不可用'); f.roomId = r.id; f.roomNo = r.roomNo; f.status = 'BOARDING'; r.status = 'OCCUPIED'; return ok(null, '已分配房间'); }
      m = path.match(/^\/api\/admin\/fosterings\/(\d+)\/complete$/); if (m && method === 'POST') { const f = state.fosterings.find(x => x.id === Number(m[1])); if (!f) return fail('寄养记录不存在'); f.status = 'COMPLETED'; const r = roomById(f.roomId); if (r) r.status = 'FREE'; return ok(null, '寄养已结束，房间已释放'); }
      m = path.match(/^\/api\/admin\/fosterings\/(\d+)\/cancel$/); if (m && method === 'POST') { const f = state.fosterings.find(x => x.id === Number(m[1])); if (!f || f.status !== 'PENDING') return fail('当前状态不能取消'); f.status = 'CANCELLED'; return ok(null, '已取消'); }
      if (method === 'GET' && path === '/api/admin/products') return ok(state.products.filter(p => !params.status || p.status === params.status));
      if (method === 'POST' && path === '/api/admin/products') { const id = body.id ? Number(body.id) : null; if (id) { const p = productById(id); if (!p) return fail('商品不存在'); Object.assign(p, body, { id }); } else state.products.push({ id: nextId(state.products), name: body.name || '新商品', category: body.category || '宠物用品', price: Number(body.price) || 0, stock: Number(body.stock) || 0, image: body.image || './assets/products/toy.svg', description: body.description || '', status: body.status || 'ON_SALE', createTime: now() }); return ok(null, '商品已保存'); }
      m = path.match(/^\/api\/admin\/products\/(\d+)$/); if (m && method === 'DELETE') { state.products = state.products.filter(p => p.id !== Number(m[1])); return ok(null, '已删除'); }
      if (method === 'GET' && path === '/api/admin/orders') return ok(state.orders.filter(o => !params.status || o.status === params.status));
      m = path.match(/^\/api\/admin\/orders\/(\d+)\/ship$/); if (m && method === 'POST') { const o = state.orders.find(x => x.id === Number(m[1])); if (!o || o.status !== 'PENDING_SHIPMENT') return fail('订单状态不可发货'); o.status = 'SHIPPED'; o.shipTime = now(); return ok(null, '已发货'); }
      if (method === 'GET' && path === '/api/admin/stray-reports') return ok(state.strays.filter(s => !params.status || s.status === params.status));
      m = path.match(/^\/api\/admin\/stray-reports\/(\d+)\/process$/); if (m && method === 'POST') { const s = state.strays.find(x => x.id === Number(m[1])); if (!s || s.status === 'PROCESSED') return fail('该上报已处理'); s.status = 'PROCESSED'; s.resultRemark = body.resultRemark || '已线下处理'; s.processTime = now(); if (body.createPet) { const pp = body.pet || {}; const np = { id: nextId(state.pets), name: pp.name || '待命名', category: pp.category || 'OTHER', breed: pp.breed || '', age: pp.age || '', gender: pp.gender || '', image: pp.image || s.image || './assets/pets/dog-3.jpg', healthStatus: pp.healthStatus || '待检查', personality: pp.personality || '已救助，待进一步检查', description: pp.description || s.description || '', status: 'AVAILABLE', source: 'RESCUED', createTime: now() }; state.pets.push(np); s.rescuedPetId = np.id; } return ok(null, '上报已处理'); }
      if (method === 'GET' && path === '/api/admin/announcements') return ok(state.announcements);
      if (method === 'POST' && path === '/api/admin/announcements') { const id = body.id ? Number(body.id) : null; if (id) { const a = state.announcements.find(x => x.id === id); if (!a) return fail('公告不存在'); Object.assign(a, body, { id }); } else state.announcements.push({ id: nextId(state.announcements), title: body.title || '未命名公告', content: body.content || '', publisher: body.publisher || '宠物之家', status: body.status || 'PUBLISHED', createTime: now() }); return ok(null, '公告已保存'); }
      m = path.match(/^\/api\/admin\/announcements\/(\d+)$/); if (m && method === 'DELETE') { state.announcements = state.announcements.filter(a => a.id !== Number(m[1])); return ok(null, '已删除'); }
      if (method === 'GET' && path === '/api/admin/users') return ok(state.users.filter(u => !params.keyword || (u.username + u.nickname + u.phone).includes(params.keyword)));
      if (method === 'POST' && path === '/api/admin/users') { const id = body.id ? Number(body.id) : null; if (id) { const u = userById(id); if (!u) return fail('用户不存在'); Object.assign(u, body, { id, balance: Number(body.balance) || 0, status: Number(body.status) || 1 }); } else state.users.push({ id: nextId(state.users), username: body.username || 'user', nickname: body.nickname || body.username || '用户', phone: body.phone || '', avatar: body.avatar || '', balance: Number(body.balance) || 0, status: Number(body.status) || 1, createTime: now() }); return ok(null, '用户已保存'); }
      m = path.match(/^\/api\/admin\/users\/(\d+)$/); if (m && method === 'DELETE') { state.users = state.users.filter(u => u.id !== Number(m[1])); return ok(null, '已删除'); }
      if (method === 'GET' && path === '/api/admin/admins') return ok(state.admins);
      if (method === 'POST' && path === '/api/admin/admins') { const id = body.id ? Number(body.id) : null; if (id) { const a = state.admins.find(x => x.id === id); if (!a) return fail('管理员不存在'); Object.assign(a, body, { id: a.id, role: a.role === 'SUPER_ADMIN' ? 'SUPER_ADMIN' : (body.role || 'ADMIN') }); } else state.admins.push({ id: nextId(state.admins), username: body.username || 'admin', nickname: body.nickname || body.username || '管理员', role: 'ADMIN', status: Number(body.status) || 1, createTime: now() }); return ok(null, '管理员已保存'); }
      m = path.match(/^\/api\/admin\/admins\/(\d+)$/); if (m && method === 'DELETE') { if (Number(m[1]) === 1) return fail('超级管理员或不存在，不能删除'); state.admins = state.admins.filter(a => a.id !== Number(m[1])); return ok(null, '已删除'); }
    }
    return fail('静态演示暂不支持该接口');
  }

  axios.defaults.adapter = function (config) {
    const method = String(config.method || 'get').toUpperCase();
    const url = String(config.url || '').split('?')[0];
    try { return handle(method, url, parseBody(config), config); }
    catch (e) { console.error('mock api error', e); return fail('静态演示请求出错'); }
  };

  if (window.Vue) {
    Vue.prototype.mockUpload = function (options) {
      const reader = new FileReader();
      reader.onload = e => options.onSuccess({ code: 0, message: '上传成功', data: { url: e.target.result } });
      reader.onerror = () => options.onError(new Error('读取图片失败'));
      reader.readAsDataURL(options.file);
    };
  }
})();
