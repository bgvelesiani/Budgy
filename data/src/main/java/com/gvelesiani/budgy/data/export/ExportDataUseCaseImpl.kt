package com.gvelesiani.budgy.data.export

import com.gvelesiani.budgy.domain.usecase.export.ExportDataUseCase
import javax.inject.Inject

class ExportDataUseCaseImpl @Inject constructor(
    private val exportService: ExportService
) : ExportDataUseCase {
    override suspend fun invoke(): String = exportService.export().toString()
}
