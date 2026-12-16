package com.pethome.service;

import com.pethome.auth.AuthService;
import com.pethome.common.BizException;
import com.pethome.mapper.PetHomeMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class PetHomeService {
    private final PetHomeMapper mapper;
    private final AuthService authService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public PetHomeService(PetHomeMapper mapper, AuthService authService) {
        this.mapper = mapper;
        this.authService = authService;
    }

    public Map<String,Object> login(String username, String password, String role) {
        if (username == null || password == null) throw new BizException("请输入用户名和密码");
        Map<String,Object> account;
        boolean admin = "ADMIN".equalsIgnoreCase(role);
        account = admin ? mapper.findAdminByUsername(username) : mapper.findUserByUsername(username);
        if (account == null || !encoder.matches(password, str(account.get("password")))) throw new BizException("用户名或密码错误");
        account.remove("password");
        String token = authService.createToken(longVal(account.get("id")), admin ? "ADMIN" : "USER", username);
        Map<String,Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", account);
        result.put("role", admin ? "ADMIN" : "USER");
        return result;
    }

    @Transactional
    public Map<String,Object> register(Map<String,Object> body) {
        String username = str(body.get("username"));
        String password = str(body.get("password"));
        if (username.length() < 3) throw new BizException("用户名至少 3 个字符");
        if (password.length() < 6) throw new BizException("密码至少 6 位");
        if (mapper.findUserByUsername(username) != null) throw new BizException("用户名已存在");
        Map<String,Object> user = new HashMap<>();
        user.put("username", username);
        user.put("password", encoder.encode(password));
        user.put("nickname", str(body.get("nickname")).isEmpty() ? username : str(body.get("nickname")));
        user.put("phone", str(body.get("phone")));
        user.put("avatar", "");
        user.put("balance", new BigDecimal("50.00"));
        user.put("status", 1);
        mapper.insertUser(user);
        return login(username, password, "USER");
    }

    public Map<String,Object> profile(Long id, String role) {
        Map<String,Object> account = "ADMIN".equals(role) ? mapper.findAdminById(id) : mapper.findUserById(id);
        if (account == null) throw new BizException(404, "账号不存在");
        account.remove("password");
        return account;
    }

    @Transactional
    public void changePassword(Long id, String role, String oldPassword, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) throw new BizException("新密码至少 6 位");
        if ("ADMIN".equals(role)) {
            Map<String,Object> a = mapper.findAdminById(id);
            if (a == null || !encoder.matches(oldPassword, str(a.get("password")))) throw new BizException("原密码不正确");
            a.put("password", encoder.encode(newPassword));
            mapper.updateAdmin(a);
        } else {
            Map<String,Object> u = mapper.findUserById(id);
            if (u == null || !encoder.matches(oldPassword, str(u.get("password")))) throw new BizException("原密码不正确");
            mapper.updateUserPassword(id, encoder.encode(newPassword));
        }
    }

    public Map<String,Object> dashboard() { return mapper.dashboardStats(); }

    public List<Map<String,Object>> listAdmins(String keyword) { return mapper.selectAdmins(keyword); }
    @Transactional public void saveAdmin(Map<String,Object> body) {
        Long id = longOrNull(body.get("id"));
        String username = str(body.get("username"));
        if (username.isEmpty()) throw new BizException("请输入管理员账号");
        if (id == null) {
            if (mapper.findAdminByUsername(username) != null) throw new BizException("管理员账号已存在");
            Map<String,Object> p = new HashMap<>();
            p.put("username", username); p.put("password", encoder.encode(str(body.get("password")).isEmpty() ? "123456" : str(body.get("password"))));
            p.put("nickname", str(body.get("nickname")).isEmpty() ? username : str(body.get("nickname")));
            p.put("role", str(body.get("role")).isEmpty() ? "ADMIN" : str(body.get("role"))); p.put("status", intVal(body.get("status"), 1));
            mapper.insertAdmin(p);
        } else {
            Map<String,Object> old = mapper.findAdminById(id); if (old == null) throw new BizException("管理员不存在");
            old.put("username", username); old.put("nickname", str(body.get("nickname")).isEmpty() ? username : str(body.get("nickname")));
            old.put("role", str(body.get("role")).isEmpty() ? old.get("role") : str(body.get("role")));
            old.put("status", intVal(body.get("status"), 1));
            if (!str(body.get("password")).isEmpty()) old.put("password", encoder.encode(str(body.get("password"))));
            mapper.updateAdmin(old);
        }
    }
    public void deleteAdmin(Long id) { if (mapper.deleteAdmin(id) == 0) throw new BizException("超级管理员或不存在，不能删除"); }

    public List<Map<String,Object>> listUsers(String keyword) { return mapper.selectUsers(keyword); }
    @Transactional public void saveUser(Map<String,Object> body) {
        Long id = longOrNull(body.get("id")); String username = str(body.get("username"));
        if (username.isEmpty()) throw new BizException("请输入用户账号");
        if (id == null) {
            if (mapper.findUserByUsername(username) != null) throw new BizException("用户账号已存在");
            Map<String,Object> p = new HashMap<>();
            p.put("username", username); p.put("password", encoder.encode(str(body.get("password")).isEmpty() ? "123456" : str(body.get("password"))));
            p.put("nickname", str(body.get("nickname")).isEmpty() ? username : str(body.get("nickname")));
            p.put("phone", str(body.get("phone"))); p.put("avatar", str(body.get("avatar")));
            p.put("balance", money(body.get("balance"), new BigDecimal("0"))); p.put("status", intVal(body.get("status"), 1));
            mapper.insertUser(p);
        } else {
            Map<String,Object> old = mapper.findUserById(id); if (old == null) throw new BizException("用户不存在");
            old.put("username", username); old.put("nickname", str(body.get("nickname")).isEmpty() ? username : str(body.get("nickname")));
            old.put("phone", str(body.get("phone"))); old.put("avatar", str(body.get("avatar")).isEmpty() ? old.get("avatar") : str(body.get("avatar")));
            old.put("balance", money(body.get("balance"), money(old.get("balance"), BigDecimal.ZERO))); old.put("status", intVal(body.get("status"), 1));
            if (!str(body.get("password")).isEmpty()) old.put("password", encoder.encode(str(body.get("password"))));
            mapper.updateUser(old);
        }
    }
    public void deleteUser(Long id) { mapper.deleteUser(id); }
    @Transactional public Map<String,Object> updateProfile(Long userId, Map<String,Object> body) {
        Map<String,Object> old = mapper.findUserById(userId);
        if (old == null) throw new BizException("用户不存在");
        old.put("nickname", str(body.get("nickname")).isEmpty() ? old.get("nickname") : str(body.get("nickname")));
        old.put("phone", str(body.get("phone")));
        if (!str(body.get("avatar")).isEmpty()) old.put("avatar", str(body.get("avatar")));
        mapper.updateUser(old);
        old.remove("password"); return old;
    }
    @Transactional public Map<String,Object> recharge(Long userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) throw new BizException("充值金额必须大于 0");
        if (amount.compareTo(new BigDecimal("10000")) > 0) throw new BizException("单次充值金额过大");
        mapper.updateUserBalance(userId, amount);
        Map<String,Object> u = mapper.findUserById(userId); u.remove("password"); return u;
    }

    public List<Map<String,Object>> listPets(String keyword, String status) { return mapper.selectPets(keyword, status); }
    public Map<String,Object> pet(Long id) { Map<String,Object> p = mapper.findPetById(id); if (p == null) throw new BizException("宠物不存在"); return p; }
    @Transactional public void savePet(Map<String,Object> body) {
        Long id = longOrNull(body.get("id")); String name = str(body.get("name"));
        if (name.isEmpty()) throw new BizException("请输入宠物名字");
        Map<String,Object> p = id == null ? new HashMap<>() : mapper.findPetById(id);
        if (p == null) throw new BizException("宠物不存在");
        p.put("name", name); p.put("category", def(str(body.get("category")), "DOG")); p.put("breed", str(body.get("breed"))); p.put("age", str(body.get("age")));
        p.put("gender", str(body.get("gender"))); p.put("image", str(body.get("image"))); p.put("healthStatus", str(body.get("healthStatus")));
        p.put("personality", str(body.get("personality"))); p.put("description", str(body.get("description"))); p.put("status", def(str(body.get("status")), "AVAILABLE")); p.put("source", def(str(body.get("source")), "PLATFORM"));
        if (id == null) mapper.insertPet(p); else { p.put("id", id); mapper.updatePet(p); }
    }
    public void deletePet(Long id) { mapper.deletePet(id); }

    public List<Map<String,Object>> listRooms(String status) { return mapper.selectRooms(status); }
    @Transactional public void saveRoom(Map<String,Object> body) {
        Long id = longOrNull(body.get("id")); String roomNo = str(body.get("roomNo"));
        if (roomNo.isEmpty()) throw new BizException("请输入房间号");
        Map<String,Object> p = id == null ? new HashMap<>() : mapper.findRoomById(id); if (p == null) throw new BizException("房间不存在");
        p.put("roomNo", roomNo); p.put("roomType", def(str(body.get("roomType")), "标准间")); p.put("pricePerDay", money(body.get("pricePerDay"), BigDecimal.ZERO));
        p.put("image", str(body.get("image"))); p.put("description", str(body.get("description"))); p.put("status", def(str(body.get("status")), "FREE"));
        if (id == null) mapper.insertRoom(p); else { p.put("id", id); mapper.updateRoom(p); }
    }
    public void deleteRoom(Long id) { mapper.deleteRoom(id); }

    public List<Map<String,Object>> listAdoptions(Long userId, String status) { return mapper.selectAdoptions(userId, status); }
    @Transactional public void adopt(Long userId, Long petId, String reason) {
        Map<String,Object> pet = mapper.findPetById(petId); if (pet == null) throw new BizException("宠物不存在");
        if (!"AVAILABLE".equals(pet.get("status"))) throw new BizException("这只宠物当前不可领养");
        if (mapper.findPendingAdoption(userId, petId) != null) throw new BizException("你已提交过这只宠物的领养申请");
        Map<String,Object> a = new HashMap<>(); a.put("userId", userId); a.put("petId", petId); a.put("reason", reason); a.put("status", "PENDING"); mapper.insertAdoption(a);
        mapper.updatePetStatus(petId, "ADOPTING");
    }
    @Transactional public void auditAdoption(Long id, boolean approved, String remark) {
        Map<String,Object> a = mapper.findAdoptionById(id); if (a == null) throw new BizException("领养申请不存在");
        if (!"PENDING".equals(a.get("status"))) throw new BizException("该申请已处理");
        mapper.updateAdoptionStatus(id, approved ? "APPROVED" : "REJECTED", remark);
        mapper.updatePetStatus(longVal(a.get("pet_id")), approved ? "ADOPTED" : "AVAILABLE");
    }
    @Transactional public void returnAdoption(Long id, Long userId) {
        Map<String,Object> a = mapper.findAdoptionById(id); if (a == null) throw new BizException("领养记录不存在");
        if (userId != null && !userId.equals(longVal(a.get("user_id")))) throw new BizException("无权操作该领养记录");
        if (!"APPROVED".equals(a.get("status"))) throw new BizException("当前领养状态不能归还");
        mapper.updateAdoptionStatus(id, "RETURNED", "用户主动归还平台"); mapper.updatePetStatus(longVal(a.get("pet_id")), "AVAILABLE");
    }

    public List<Map<String,Object>> listFosterings(Long userId, String status) { return mapper.selectFosterings(userId, status); }
    @Transactional public void createFostering(Long userId, Map<String,Object> body) {
        String petName = str(body.get("petName")); String petType = str(body.get("petType")); String start = str(body.get("startDate")); String end = str(body.get("endDate"));
        if (petName.isEmpty() || petType.isEmpty() || start.isEmpty() || end.isEmpty()) throw new BizException("请完整填写寄养信息");
        Map<String,Object> f = new HashMap<>(); f.put("userId", userId); f.put("petName", petName); f.put("petType", petType); f.put("startDate", start); f.put("endDate", end); f.put("notes", str(body.get("notes"))); f.put("status", "PENDING"); mapper.insertFostering(f);
    }
    @Transactional public void assignRoom(Long id, Long roomId) {
        Map<String,Object> f = mapper.findFosteringById(id); if (f == null) throw new BizException("寄养申请不存在");
        if (!"PENDING".equals(f.get("status"))) throw new BizException("该寄养申请当前不能分配房间");
        Map<String,Object> room = mapper.findRoomById(roomId); if (room == null) throw new BizException("房间不存在");
        if (!"FREE".equals(room.get("status"))) throw new BizException("该房间当前不可用");
        mapper.assignFosteringRoom(id, roomId); mapper.updateRoomStatus(roomId, "OCCUPIED");
    }
    @Transactional public void completeFostering(Long id) {
        Map<String,Object> f = mapper.findFosteringById(id); if (f == null) throw new BizException("寄养记录不存在");
        if ("COMPLETED".equals(f.get("status"))) return;
        mapper.completeFostering(id);
        if (f.get("room_id") != null) mapper.updateRoomStatus(longVal(f.get("room_id")), "FREE");
    }
    @Transactional public void cancelFostering(Long id, Long userId, boolean admin) {
        Map<String,Object> f = mapper.findFosteringById(id); if (f == null) throw new BizException("寄养记录不存在");
        if (!admin && !userId.equals(longVal(f.get("user_id")))) throw new BizException("无权操作");
        if (!"PENDING".equals(f.get("status"))) throw new BizException("当前状态不能取消");
        mapper.updateFosteringStatus(id, "CANCELLED");
    }

    public List<Map<String,Object>> listProducts(String keyword, String status) { return mapper.selectProducts(keyword, status); }
    @Transactional public void saveProduct(Map<String,Object> body) {
        Long id = longOrNull(body.get("id")); String name = str(body.get("name")); if (name.isEmpty()) throw new BizException("请输入商品名称");
        Map<String,Object> p = id == null ? new HashMap<>() : mapper.findProductById(id); if (p == null) throw new BizException("商品不存在");
        p.put("name", name); p.put("category", def(str(body.get("category")), "宠物用品")); p.put("price", money(body.get("price"), BigDecimal.ZERO)); p.put("stock", intVal(body.get("stock"), 0));
        p.put("image", str(body.get("image"))); p.put("description", str(body.get("description"))); p.put("status", def(str(body.get("status")), "ON_SALE"));
        if (id == null) mapper.insertProduct(p); else { p.put("id", id); mapper.updateProduct(p); }
    }
    public void deleteProduct(Long id) { mapper.deleteProduct(id); }

    public List<Map<String,Object>> listOrders(Long userId, String status) { return mapper.selectOrders(userId, status); }
    @Transactional public Map<String,Object> createOrder(Long userId, Map<String,Object> body) {
        Long productId = longVal(body.get("productId")); int quantity = intVal(body.get("quantity"), 1);
        if (quantity <= 0 || quantity > 99) throw new BizException("购买数量不正确");
        Map<String,Object> product = mapper.findProductById(productId); if (product == null || !"ON_SALE".equals(product.get("status"))) throw new BizException("商品已下架或不存在");
        int stock = intVal(product.get("stock"), 0); if (stock < quantity) throw new BizException("商品库存不足");
        BigDecimal total = money(product.get("price"), BigDecimal.ZERO).multiply(new BigDecimal(quantity));
        Map<String,Object> user = mapper.findUserById(userId); if (user == null) throw new BizException("用户不存在");
        if (money(user.get("balance"), BigDecimal.ZERO).compareTo(total) < 0) throw new BizException("余额不足，请先到个人中心充值");
        if (mapper.updateUserBalance(userId, total.negate()) == 0) throw new BizException("余额扣减失败");
        mapper.updateProductStock(productId, stock - quantity);
        String orderNo = "PH" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + String.format("%03d", new Random().nextInt(1000));
        Map<String,Object> o = new HashMap<>(); o.put("orderNo", orderNo); o.put("userId", userId); o.put("productId", productId); o.put("productName", product.get("name")); o.put("productImage", product.get("image"));
        o.put("quantity", quantity); o.put("totalAmount", total); o.put("receiverName", str(body.get("receiverName"))); o.put("receiverPhone", str(body.get("receiverPhone"))); o.put("receiverAddress", str(body.get("receiverAddress"))); o.put("status", "PENDING_SHIPMENT");
        if (str(o.get("receiverName")).isEmpty() || str(o.get("receiverPhone")).isEmpty() || str(o.get("receiverAddress")).isEmpty()) throw new BizException("请填写收货信息");
        mapper.insertOrder(o); o.put("id", mapper.lastInsertId()); return o;
    }
    public void shipOrder(Long id) { if (mapper.shipOrder(id) == 0) throw new BizException("订单状态不可发货"); }
    public void receiveOrder(Long id, Long userId) { if (mapper.receiveOrder(id, userId) == 0) throw new BizException("订单状态不可确认收货"); }

    public List<Map<String,Object>> listStray(Long userId, String status) { return mapper.selectStrayReports(userId, status); }
    @Transactional public void createStray(Long userId, Map<String,Object> body) {
        String title = str(body.get("title")); String location = str(body.get("location"));
        if (title.isEmpty() || location.isEmpty()) throw new BizException("请填写上报标题和地点");
        Map<String,Object> p = new HashMap<>(); p.put("userId", userId); p.put("title", title); p.put("location", location); p.put("description", str(body.get("description"))); p.put("image", str(body.get("image"))); p.put("contact", str(body.get("contact"))); mapper.insertStrayReport(p);
    }
    @Transactional public void processStray(Long id, Map<String,Object> body) {
        Map<String,Object> report = mapper.findStrayReportById(id); if (report == null) throw new BizException("上报记录不存在");
        if ("PROCESSED".equals(report.get("status"))) throw new BizException("该上报已处理");
        Long petId = null;
        if (Boolean.TRUE.equals(body.get("createPet")) || "true".equals(String.valueOf(body.get("createPet")))) {
            Map<String,Object> pet = new HashMap<>();
            Map<String,Object> pp = body.get("pet") instanceof Map ? (Map<String,Object>) body.get("pet") : body;
            pet.put("name", def(str(pp.get("name")), "待命名")); pet.put("category", def(str(pp.get("category")), "OTHER")); pet.put("breed", str(pp.get("breed"))); pet.put("age", str(pp.get("age"))); pet.put("gender", str(pp.get("gender")));
            pet.put("image", str(pp.get("image")).isEmpty() ? str(report.get("image")) : str(pp.get("image"))); pet.put("healthStatus", def(str(pp.get("healthStatus")), "待检查")); pet.put("personality", str(pp.get("personality"))); pet.put("description", def(str(pp.get("description")), str(report.get("description")))); pet.put("status", "AVAILABLE"); pet.put("source", "RESCUED");
            mapper.insertPet(pet); petId = mapper.lastInsertId();
        }
        mapper.processStrayReport(id, str(body.get("resultRemark")).isEmpty() ? "已线下处理" : str(body.get("resultRemark")), petId);
    }

    public List<Map<String,Object>> listAnnouncements(String status) { return mapper.selectAnnouncements(status); }
    @Transactional public void saveAnnouncement(Map<String,Object> body) {
        Long id = longOrNull(body.get("id")); String title = str(body.get("title")); if (title.isEmpty()) throw new BizException("请输入公告标题");
        Map<String,Object> a = id == null ? new HashMap<>() : mapper.findAnnouncementById(id); if (a == null) throw new BizException("公告不存在");
        a.put("title", title); a.put("content", str(body.get("content"))); a.put("publisher", def(str(body.get("publisher")), "宠物之家")); a.put("status", def(str(body.get("status")), "PUBLISHED"));
        if (id == null) mapper.insertAnnouncement(a); else { a.put("id", id); mapper.updateAnnouncement(a); }
    }
    public void deleteAnnouncement(Long id) { mapper.deleteAnnouncement(id); }

    private String str(Object v) { return v == null ? "" : String.valueOf(v).trim(); }
    private String def(String v, String d) { return v == null || v.isEmpty() ? d : v; }
    private Long longOrNull(Object v) { if (v == null || String.valueOf(v).trim().isEmpty()) return null; return Long.valueOf(String.valueOf(v)); }
    private Long longVal(Object v) { Long n = longOrNull(v); if (n == null) throw new BizException("缺少必要编号"); return n; }
    private int intVal(Object v, int d) { if (v == null || String.valueOf(v).trim().isEmpty()) return d; if (v instanceof Number) return ((Number)v).intValue(); return Integer.parseInt(String.valueOf(v)); }
    private BigDecimal money(Object v, BigDecimal d) { if (v == null || String.valueOf(v).trim().isEmpty()) return d; if (v instanceof BigDecimal) return (BigDecimal)v; return new BigDecimal(String.valueOf(v)); }
}
