package com.zalphion.controwl.source

import com.zalphion.controwl.Controwl
import com.zalphion.controwl.dto.ApplicationDto
import com.zalphion.controwl.lib.ResultK

class StaticControwl(private val bundle: ApplicationDto) : Controwl {
    override fun getBundle() = ResultK.Success(bundle)
}
