package com.fms.app.userModels;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fms.app.employee.models.Employee;
import com.fms.app.helpdesk.models.CraftsPerson;

@Entity
@Table(name = "fm_users")
public class User implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="user_id")
	private Integer userId;
	
	@Column(name="user_name")
	private String userName;
	
	@Column(name="em_id", nullable = true)
	private Integer emId;
	
	@Column(name="user_status")
	private String userStatus;
	
	@Column(name="user_role_id")
	private Integer userRoleId;
	
	@Column(name="user_pwd")
	private String userPwd;
	
	@Column(name="date_pwd_changed")
	private Date datePwdChanged;
	
	@Column(name="device_id")
	private String deviceId;
	
	@Column(name="ip_address")
	private String ipAddress;
	
	@Column(name="failed_login_attempts")
	private Integer failedLoginAttempts;
	
	@Column(name="technician_id")
	private Integer technicianId;
	
	@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "em_id", referencedColumnName = "em_id", insertable = false, updatable = false)
	private Employee emEmployee;

	@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "technician_id", referencedColumnName = "cf_id", insertable = false, updatable = false)
	private CraftsPerson technician;
	
	@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_role_id", referencedColumnName = "user_role_id", insertable = false, updatable = false)
	private UserRoles userroles;
	
	/**
	 * 
	 */
	public User() {
	}

	/**
	 * @return the userId
	 */
	public Integer getUserId() {
		return userId;
	}

	/**
	 * @param userId the userId to set
	 */
	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	/**
	 * @return the userName
	 */
	public String getUserName() {
		return userName;
	}

	/**
	 * @param userName the userName to set
	 */
	public void setUserName(String userName) {
		this.userName = userName;
	}

	/**
	 * @return the emId
	 */
	public Integer getEmId() {
		return emId;
	}

	/**
	 * @param emId the emId to set
	 */
	public void setEmId(Integer emId) {
		this.emId = emId;
	}

	/**
	 * @return the userStatus
	 */
	public String getUserStatus() {
		return userStatus;
	}

	/**
	 * @param userStatus the userStatus to set
	 */
	public void setUserStatus(String userStatus) {
		this.userStatus = userStatus;
	}

	/**
	 * @return the userPwd
	 */
	public String getUserPwd() {
		return userPwd;
	}

	/**
	 * @param userPwd the userPwd to set
	 */
	public void setUserPwd(String userPwd) {
		this.userPwd = userPwd;
	}

	/**
	 * @return the datePwdChanged
	 */
	public Date getDatePwdChanged() {
		return datePwdChanged;
	}

	/**
	 * @param datePwdChanged the datePwdChanged to set
	 */
	public void setDatePwdChanged(Date datePwdChanged) {
		this.datePwdChanged = datePwdChanged;
	}

	/**
	 * @return the deviceId
	 */
	public String getDeviceId() {
		return deviceId;
	}

	/**
	 * @param deviceId the deviceId to set
	 */
	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	/**
	 * @return the ipAddress
	 */
	public String getIpAddress() {
		return ipAddress;
	}

	/**
	 * @param ipAddress the ipAddress to set
	 */
	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}

	/**
	 * @return the failedLoginAttempts
	 */
	public Integer getFailedLoginAttempts() {
		return failedLoginAttempts;
	}

	/**
	 * @param failedLoginAttempts the failedLoginAttempts to set
	 */
	public void setFailedLoginAttempts(Integer failedLoginAttempts) {
		this.failedLoginAttempts = failedLoginAttempts;
	}

	/**
	 * @return the technicianId
	 */
	public Integer getTechnicianId() {
		return technicianId;
	}

	/**
	 * @param technicianId the technicianId to set
	 */
	public void setTechnicianId(Integer technicianId) {
		this.technicianId = technicianId;
	}

	/**
	 * @return the emEmployee
	 */
	public Employee getEmEmployee() {
		return emEmployee;
	}

	/**
	 * @param emEmployee the emEmployee to set
	 */
	public void setEmEmployee(Employee emEmployee) {
		this.emEmployee = emEmployee;
	}

	

	public CraftsPerson getTechnician() {
		return technician;
	}

	public void setTechnician(CraftsPerson technician) {
		this.technician = technician;
	}

	public Integer getUserRoleId() {
		return userRoleId;
	}

	public void setUserRoleId(Integer userRoleId) {
		this.userRoleId = userRoleId;
	}

	public UserRoles getUserroles() {
		return userroles;
	}

	public void setUserroles(UserRoles userroles) {
		this.userroles = userroles;
	}
	
}
