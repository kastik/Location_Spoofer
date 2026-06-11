package com.kastik.locationspoofer.domain.usecase

import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Result
import com.kastik.locationspoofer.domain.model.Route
import com.kastik.locationspoofer.domain.repository.RoutesRepository
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.map
import javax.inject.Inject


class GetSavedRoutesUseCase @Inject constructor(
    private val repo: RoutesRepository
) {
    operator fun invoke() = repo.getSavedRoutes().map { it.toImmutableList() }
}

class SaveRouteUseCase @Inject constructor(
    private val repo: RoutesRepository
) {
    suspend operator fun invoke(route: Route) = repo.saveRoute(route)
}

class UpdateRouteUseCase @Inject constructor(
    private val repo: RoutesRepository
) {
    suspend operator fun invoke(route: Route) = repo.updateRoute(route)
}

class DeleteRouteUseCase @Inject constructor(
    private val repo: RoutesRepository
) {
    suspend operator fun invoke(route: Route) = repo.deleteRoute(route)
}

class ComputeRoutePolylinesUseCase @Inject constructor(
    private val repo: RoutesRepository
) {
    suspend operator fun invoke(waypoints: List<Location>) = repo.computeRoute(waypoints)
}

class CheckIfRouteIsSavedUseCase @Inject constructor(
    private val repo: RoutesRepository
) {
    suspend operator fun invoke(locations: List<Location>): Boolean =
        repo.checkIfRouteIsSaved(locations)
}
