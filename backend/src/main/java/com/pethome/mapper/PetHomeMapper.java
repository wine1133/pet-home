package com.pethome.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface PetHomeMapper {
    Map<String,Object> findAdminByUsername(@Param("username") String username);
    Map<String,Object> findAdminById(@Param("id") Long id);
    List<Map<String,Object>> selectAdmins(@Param("keyword") String keyword);
    int insertAdmin(Map<String,Object> p);
    int updateAdmin(Map<String,Object> p);
    int deleteAdmin(@Param("id") Long id);

    Map<String,Object> findUserByUsername(@Param("username") String username);
    Map<String,Object> findUserById(@Param("id") Long id);
    List<Map<String,Object>> selectUsers(@Param("keyword") String keyword);
    int insertUser(Map<String,Object> p);
    int updateUser(Map<String,Object> p);
    int updateUserPassword(@Param("id") Long id, @Param("password") String password);
    int updateUserBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);
    int deleteUser(@Param("id") Long id);

    List<Map<String,Object>> selectPets(@Param("keyword") String keyword, @Param("status") String status);
    Map<String,Object> findPetById(@Param("id") Long id);
    int insertPet(Map<String,Object> p);
    int updatePet(Map<String,Object> p);
    int updatePetStatus(@Param("id") Long id, @Param("status") String status);
    int deletePet(@Param("id") Long id);

    List<Map<String,Object>> selectRooms(@Param("status") String status);
    Map<String,Object> findRoomById(@Param("id") Long id);
    int insertRoom(Map<String,Object> p);
    int updateRoom(Map<String,Object> p);
    int updateRoomStatus(@Param("id") Long id, @Param("status") String status);
    int deleteRoom(@Param("id") Long id);

    List<Map<String,Object>> selectAdoptions(@Param("userId") Long userId, @Param("status") String status);
    Map<String,Object> findAdoptionById(@Param("id") Long id);
    int insertAdoption(Map<String,Object> p);
    int updateAdoptionStatus(@Param("id") Long id, @Param("status") String status, @Param("remark") String remark);
    Long findPendingAdoption(@Param("userId") Long userId, @Param("petId") Long petId);

    List<Map<String,Object>> selectFosterings(@Param("userId") Long userId, @Param("status") String status);
    Map<String,Object> findFosteringById(@Param("id") Long id);
    int insertFostering(Map<String,Object> p);
    int assignFosteringRoom(@Param("id") Long id, @Param("roomId") Long roomId);
    int completeFostering(@Param("id") Long id);
    int updateFosteringStatus(@Param("id") Long id, @Param("status") String status);

    List<Map<String,Object>> selectProducts(@Param("keyword") String keyword, @Param("status") String status);
    Map<String,Object> findProductById(@Param("id") Long id);
    int insertProduct(Map<String,Object> p);
    int updateProduct(Map<String,Object> p);
    int updateProductStock(@Param("id") Long id, @Param("stock") Integer stock);
    int deleteProduct(@Param("id") Long id);

    List<Map<String,Object>> selectOrders(@Param("userId") Long userId, @Param("status") String status);
    Map<String,Object> findOrderById(@Param("id") Long id);
    int insertOrder(Map<String,Object> p);
    int shipOrder(@Param("id") Long id);
    int receiveOrder(@Param("id") Long id, @Param("userId") Long userId);

    List<Map<String,Object>> selectStrayReports(@Param("userId") Long userId, @Param("status") String status);
    Map<String,Object> findStrayReportById(@Param("id") Long id);
    int insertStrayReport(Map<String,Object> p);
    int processStrayReport(@Param("id") Long id, @Param("remark") String remark, @Param("petId") Long petId);

    List<Map<String,Object>> selectAnnouncements(@Param("status") String status);
    Map<String,Object> findAnnouncementById(@Param("id") Long id);
    int insertAnnouncement(Map<String,Object> p);
    int updateAnnouncement(Map<String,Object> p);
    int deleteAnnouncement(@Param("id") Long id);

    Map<String,Object> dashboardStats();
    Long lastInsertId();
}
