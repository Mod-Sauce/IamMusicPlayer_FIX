package dev.felnull.imp.netmusiclist

import dev.felnull.imp.client.music.playlist.IMPPlaylistLoaders

object IMPNetMusicList {
    fun init() {
        IMPPlaylistLoaders.registry(NetMusicPlayListLoader())
    }
}
