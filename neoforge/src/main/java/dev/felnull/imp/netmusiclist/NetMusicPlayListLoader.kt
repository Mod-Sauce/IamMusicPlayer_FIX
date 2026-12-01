package dev.felnull.imp.netmusiclist

import com.gly091020.netMusicListNeoforge.NetMusicList
import com.gly091020.netMusicListNeoforge.item.NetMusicListItem
import com.gly091020.netMusicListNeoforge.item.components.MusicListComponent
import dev.felnull.imp.client.music.netmusic.NetMusicUtil
import dev.felnull.imp.client.music.netmusic.URLType
import dev.felnull.imp.client.music.playlist.IPlaylistLoader
import dev.felnull.imp.client.music.playlist.IPlaylistResolver
import dev.felnull.imp.client.music.playlist.PlaylistResult
import dev.felnull.imp.music.resource.ImageInfo
import dev.felnull.imp.music.resource.Music
import net.minecraft.client.Minecraft

class NetMusicPlayListLoader : IPlaylistLoader {
    override fun getID(): String {
        return "netMusicPlaylist"
    }

    override fun getResolver(id: String?): IPlaylistResolver {
        return Resolver()
    }

    private class Resolver : IPlaylistResolver("net_music_play_list") {
        override fun run() {
            val player = Minecraft.getInstance().player
            if (player == null) {
                setFailure("No player")
                return
            }
            val itemStack = player.mainHandItem
            if (itemStack != NetMusicList.MUSIC_LIST_ITEM) {
                setFailure("No playlist item")
                return
            }
            val data: MusicListComponent? =
                NetMusicListItem.getComponent(itemStack)
            if (data == null) {
                setFailure("No data")
                return
            }

            val musics: MutableList<Music?>
            try {
                musics = NetMusicUtil.getMusicsData(
                    data.songInfos().stream()
                        .filter { info -> URLType.SONG.isMatch(info.songUrl) }
                        .map { info ->
                            java.util.Objects.requireNonNull<String?>(URLType.SONG.getMatch(info.songUrl))
                                ?.toLong()
                        }.toList()
                )
            } catch (e: java.lang.Exception) {
                setFailure(e)
                return
            }

            result = PlaylistResult(
                "net_music_play_list",
                musics.size,
                itemStack.hoverName.string,
                player.displayName!!.string,
                ImageInfo.EMPTY,
                IPlaylistLoader.createEntriesFromMusics(musics),
                musics
            )
        }
    }
}
