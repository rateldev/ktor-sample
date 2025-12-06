package com.example.repositories.auth

import com.example.models.transmissionModels.user.UserAddress
import com.example.repositories.auth.interfaces.IUserAddressRepository

class UserAddressRepository : IUserAddressRepository {

    override fun createAddress(address: UserAddress): Boolean {
        TODO("Not yet implemented")
    }


    override fun findAddressById(addressId: String): UserAddress? {
        TODO("Not yet implemented")
    }

    override fun findAllAddressesByUserId(userId: String): List<UserAddress> {
        TODO("Not yet implemented")
    }

    override fun updateAddress(
        addressId: String,
        updatedAddress: UserAddress
    ): Boolean {
        TODO("Not yet implemented")
    }

    override fun deleteAddress(addressId: String): Boolean {
        TODO("Not yet implemented")
    }

}