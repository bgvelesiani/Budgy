package com.gvelesiani.budgy.domain.usecase.export

interface ExportDataUseCase {
    suspend operator fun invoke(): String // URI string, converted to Uri in presentation layer
}
