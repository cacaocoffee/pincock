package com.kms.pincock.core.data.fake

import com.kms.pincock.core.data.seed.SeedGroups
import com.kms.pincock.core.data.seed.SeedMemories
import com.kms.pincock.core.data.seed.SeedPlaces
import com.kms.pincock.core.data.seed.SeedSessions
import com.kms.pincock.core.data.seed.SeedStages
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.Memory
import com.kms.pincock.core.model.Place
import com.kms.pincock.core.model.Session
import com.kms.pincock.core.model.Stage
import com.kms.pincock.core.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory single source of truth. All fake repositories read/write through this.
 * State survives ViewModel recreation (Singleton scope) but resets on process death.
 */
@Singleton
class FakePincockData @Inject constructor() {
    // Starts logged-out so the login screen shows on first launch; signIn() populates it.
    val currentUser: MutableStateFlow<User?> = MutableStateFlow(null)
    val groups: MutableStateFlow<List<Group>> = MutableStateFlow(SeedGroups.ALL)
    val sessions: MutableStateFlow<List<Session>> = MutableStateFlow(SeedSessions.ALL)
    val stages: MutableStateFlow<List<Stage>> = MutableStateFlow(SeedStages.ALL)
    val places: MutableStateFlow<List<Place>> = MutableStateFlow(SeedPlaces.ALL)
    val memories: MutableStateFlow<List<Memory>> = MutableStateFlow(SeedMemories.ALL)
}
