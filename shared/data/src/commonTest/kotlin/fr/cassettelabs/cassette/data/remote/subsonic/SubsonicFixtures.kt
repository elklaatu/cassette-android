package fr.cassettelabs.cassette.data.remote.subsonic

/**
 * Recorded Subsonic/OpenSubsonic JSON bodies for offline tests.
 * Prefer extending these over calling a live server.
 */
internal object SubsonicFixtures {
    const val BASE_URL = "http://cassette.test"

    val search3Ok =
        """
        {
          "subsonic-response": {
            "status": "ok",
            "version": "1.16.1",
            "type": "navidrome",
            "searchResult3": {
              "artist": [
                { "id": "ar1", "name": "Fixture Artist", "albumCount": 1, "coverArt": "ar-cover" }
              ],
              "album": [
                {
                  "id": "al1",
                  "name": "Fixture Album",
                  "artist": "Fixture Artist",
                  "artistId": "ar1",
                  "coverArt": "al-cover",
                  "created": "2024-01-01T00:00:00Z"
                }
              ],
              "song": [
                {
                  "id": "tr1",
                  "title": "Fixture Song",
                  "artist": "Fixture Artist",
                  "artistId": "ar1",
                  "albumId": "al1",
                  "album": "Fixture Album",
                  "coverArt": "tr-cover",
                  "track": 1,
                  "duration": 180
                }
              ]
            }
          }
        }
        """.trimIndent()

    val getArtistsOk =
        """
        {
          "subsonic-response": {
            "status": "ok",
            "version": "1.16.1",
            "type": "navidrome",
            "artists": {
              "index": [
                {
                  "name": "F",
                  "artist": [
                    { "id": "ar1", "name": "Fixture Artist", "albumCount": 1, "coverArt": "ar-cover" }
                  ]
                }
              ]
            }
          }
        }
        """.trimIndent()

    val getLyricsBySongIdOk =
        """
        {
          "subsonic-response": {
            "status": "ok",
            "version": "1.16.1",
            "type": "navidrome",
            "lyricsList": {
              "structuredLyrics": [
                {
                  "displayArtist": "Fixture Artist",
                  "displayTitle": "Fixture Song",
                  "lang": "en",
                  "offset": 0,
                  "synced": true,
                  "line": [
                    { "start": 0, "value": "Line one" },
                    { "start": 1500, "value": "Line two" }
                  ]
                }
              ]
            }
          }
        }
        """.trimIndent()

    val failed =
        """
        {
          "subsonic-response": {
            "status": "failed",
            "version": "1.16.1",
            "error": { "code": 0, "message": "fixture failure" }
          }
        }
        """.trimIndent()
}
