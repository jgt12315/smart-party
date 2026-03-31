package com.smartparty.user;

import jakarta.persistence.*;

@Entity
@Table(name = "user_details")
public class UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", unique = true, nullable = false)
    private Long userId;

    private String gender;
    private String nation;
    private String nativeProvince;
    private String nativeCity;
    private String nativeDistrict;
    private String idCard;
    private String birthday; // yyyy-MM-dd
    private String phone;
    private String homeAddress;
    private Boolean leagueMember;
    
    @Column(name = "party_post")
    private String partyPost;
    
    @Column(name = "join_party_time")
    private String joinPartyTime;
    
    @Column(name = "extra_info", columnDefinition = "JSON")
    private String extraInfo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getNation() { return nation; }
    public void setNation(String nation) { this.nation = nation; }
    public String getNativeProvince() { return nativeProvince; }
    public void setNativeProvince(String nativeProvince) { this.nativeProvince = nativeProvince; }
    public String getNativeCity() { return nativeCity; }
    public void setNativeCity(String nativeCity) { this.nativeCity = nativeCity; }
    public String getNativeDistrict() { return nativeDistrict; }
    public void setNativeDistrict(String nativeDistrict) { this.nativeDistrict = nativeDistrict; }
    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }
    public String getBirthday() { return birthday; }
    public void setBirthday(String birthday) { this.birthday = birthday; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getHomeAddress() { return homeAddress; }
    public void setHomeAddress(String homeAddress) { this.homeAddress = homeAddress; }
    public Boolean getLeagueMember() { return leagueMember; }
    public void setLeagueMember(Boolean leagueMember) { this.leagueMember = leagueMember; }
    public String getPartyPost() { return partyPost; }
    public void setPartyPost(String partyPost) { this.partyPost = partyPost; }
    public String getJoinPartyTime() { return joinPartyTime; }
    public void setJoinPartyTime(String joinPartyTime) { this.joinPartyTime = joinPartyTime; }
    public String getExtraInfo() { return extraInfo; }
    public void setExtraInfo(String extraInfo) { this.extraInfo = extraInfo; }
}
