package red.man10.velocity.manager

import com.velocitypowered.api.proxy.Player
import net.kyori.adventure.text.Component
import net.kyori.adventure.title.Title
import red.man10.velocity.manager.config.Config
import red.man10.velocity.manager.config.sub.MessageConfig
import java.time.Duration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

object AuthProvider {

    private val titleDelay = Duration.ofSeconds(3)
    private val titleTimes = Title.Times.times(
        Duration.ofMillis(500),
        Duration.ofSeconds(30),
        Duration.ofSeconds(1)
    )

    val codeMap = ConcurrentHashMap<UUID, String>()

    fun showAuthenticationMessage(p: Player) {

        val config = Config.getOrThrow<MessageConfig>()

        val code = String.format("%06d", Random.nextInt(999999))
        codeMap[p.uniqueId] = code

        p.sendMessage(VelocityMan10Manager.miniMessage(
            config.authenticationMessage.replace("%code%", code)
        ))
        showAuthenticationTitle(p, code)
    }

    // A title sent while the player is still joining a server is not shown, so send it again once they are in
    fun showAuthenticationTitleLater(p: Player) {
        VelocityMan10Manager.proxy.scheduler.buildTask(VelocityMan10Manager.plugin, Runnable {
            if (!p.isActive) return@Runnable
            val code = codeMap[p.uniqueId] ?: return@Runnable
            showAuthenticationTitle(p, code)
        }).delay(titleDelay).schedule()
    }

    private fun showAuthenticationTitle(p: Player, code: String) {
        val config = Config.getOrThrow<MessageConfig>()

        p.showTitle(Title.title(
            VelocityMan10Manager.miniMessage(
                config.authenticationTitle.replace("%code%", code)
            ),
            VelocityMan10Manager.miniMessage(
                config.authenticationSubtitle.replace("%code%", code)
            ),
            titleTimes
        ))
    }

    // Removes the code in the same step as the match so that two chat messages arriving at once cannot both pass
    fun verifyCode(p: Player, input: String): Boolean {
        return codeMap.remove(p.uniqueId, input)
    }
}