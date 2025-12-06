package com.example.models.databaseTableModels.common

import org.jetbrains.exposed.sql.Table

object UserAddresses : Table() {
    val addressId = varchar("addressId", 50)
    val userId = varchar("userId", 50)
    val recipientName = varchar("recipientName", 255) // 收件人姓名
    val phoneNumber = varchar("phoneNumber", 255)// 联系电话
    val province = varchar("province", 20) // 省份
    val city = varchar("city", 255) // 城市
    val district = varchar("district", 255) // 区/县
    val street = varchar("street", 255) // 街道
    val residentialCommunity = varchar("residentialCommunity", 255) // 小区/居住区，可选
    val buildingNumber = varchar("buildingNumber", 255) // 楼栋号，可选
    val unitNumber = varchar("unitNumber", 255)  // 单元号，可选
    val roomNumber = varchar("roomNumber", 255) // 房间/门牌号
    val zipCode = varchar("zipCode", 255) // 邮编

    // 明确指定主键
    override val primaryKey = PrimaryKey(addressId, name = "PK_UserAddresses_address_Id")

}