package com.sonora.player.data.preferences

enum class BottomNavStyle(val label: String) {
    DEFAULT("Default"),
    FLOATING_CAPSULE("Floating Capsule"),
    SHARP_EDITORIAL_RAIL("Sharp Editorial Rail"),
    BUBBLY_POP_DOCK("Bubbly Pop Dock"),
    SKEWED_HUD_BAR("Skewed HUD Bar"),
    MINIMAL_DOT_STRIP("Minimal Dot Strip")
}

enum class SongRowStyle(val label: String) {
    DEFAULT("Default"),
    CLASSIC_GALLERY("Classic Gallery"),
    VINYL_SLEEVE_STRIP("Vinyl Sleeve Strip"),
    POP_STICKER_CARDS("Pop Sticker Cards"),
    NEWSPAPER_ZINE("Newspaper / Zine"),
    SLANTED_ARCADE("Slanted Arcade Bars")
}

enum class BackgroundAtmosphere(val label: String) {
    DEFAULT("Default"),
    PURE_INK("Pure Ink / Paper"),
    ANALOG_FILM_GRAIN("Analog Film Grain"),
    FLOATING_BOKEH("Floating Bokeh Orbs"),
    RETRO_HALFTONE("Retro Halftone Dots"),
    BLUEPRINT_SYNTH_GRID("Blueprint / Synth Grid")
}

enum class MiniPlayerArch(val label: String) {
    DEFAULT("Default"),
    DOCKED_GLASS("Docked Glass Bar"),
    FLOATING_VINYL_COIN("Floating Vinyl Coin"),
    TAPE_DECK("Full-Width Tape Deck"),
    SPLIT_COLOR_POP_PILL("Split-Color Pop Pill"),
    MINIMAL_LYRIC_TICKER("Minimal Lyric Ticker")
}

enum class GridCardFrameStyle(val label: String) {
    DEFAULT("Default"),
    BORDERLESS_SOFT("Borderless Soft"),
    POLAROID_MATTE("Polaroid Matte"),
    VINYL_PEEKING_SLEEVE("Vinyl Peeking Sleeve"),
    OFFSET_POP_SHADOW("Offset Pop Shadow"),
    CIRCULAR_MEDALLION("Circular Medallion")
}

enum class HomeHeaderStyle(val label: String) {
    DEFAULT("Default"),
    MINIMAL_SERIF("Minimal Serif"),
    EDITORIAL_MASTHEAD("Editorial Masthead"),
    WEATHER_TONE_CARD("Weather-Tone Card"),
    CASSETTE_STAMP("Cassette Stamp"),
    ANGLED_CALLING_CARD("Angled Calling Card")
}

enum class VisualizerStyle(val label: String) {
    DEFAULT("Default"),
    SOFT_PILL_BARS("Soft Pill Bars"),
    CLASSIC_LED_MATRIX("Classic LED Matrix"),
    SMOOTH_RIBBON_WAVE("Smooth Ribbon Wave"),
    CIRCULAR_RADIAL_BURST("Circular Radial Burst"),
    SHARP_BRUTALIST_NEEDLES("Sharp Brutalist Needles")
}

enum class NowPlayingButtonStyle(val label: String) {
    DEFAULT("Default"),
    CLEAN_CIRCLES("Clean Circles"),
    CHUNKY_SQUIRCLE_DOCK("Chunky Squircle Dock"),
    ARCHITECTURAL_OUTLINED("Architectural Outlined"),
    SKEWED_ACTION_SHARDS("Skewed Action Shards"),
    HARDWARE_TACTILE_KNOBS("Hardware Tactile Knobs")
}

enum class ScreenTransitionStyle(val label: String) {
    DEFAULT("Default"),
    GENTLE_FADE("Gentle Fade"),
    SLIDE_PARALLAX("Slide & Parallax"),
    BOUNCY_POP_ZOOM("Bouncy Pop Zoom"),
    DIAGONAL_SLASH_WIPE("Diagonal Slash Wipe"),
    VERTICAL_CURTAIN("Vertical Curtain")
}

enum class IconographyStyle(val label: String) {
    DEFAULT("Default"),
    LIGHT_GALLERY("Light Gallery"),
    BOLD_FILLED_POP("Bold Filled Pop"),
    SHARP_GEOMETRIC("Sharp Geometric"),
    TWO_TONE_DUOTONE("Two-Tone Duotone"),
    MINIMAL_TEXT_ONLY("Minimal Text-Only")
}


enum class PlaylistHeaderStyle(val label: String) {
    BUBBLY_HERO("Bubbly Hero"),
    VINYL_STAGE("Vinyl Stage"),
    NEON_CYBER("Neon Cyber"),
    MAGAZINE_POSTER("Magazine Poster"),
    CALLING_CARD("Showtime Card")
}

enum class PlaylistBrowseStyle(val label: String) {
    BUBBLY_CARDS("Bubbly Cards"),
    COMPACT_MINIMAL("Compact Minimal"),
    GRID_GALLERY("Artwork Grid"),
    ZINE_NUMBERED("Zine Index"),
    ARCADE_STRIP("Arcade Bars")
}

enum class PlaylistIconStyle(val label: String) {
    COLLAGE_4("4-Art Collage"),
    VINYL_DISC("Vinyl Disc"),
    NEON_MONOGRAM("Monogram Badge"),
    HEART_SPARKLE("Sparkle Emblem"),
    CUSTOM_PHOTO("Custom Photo")
}

enum class PlaylistMotionStyle(val label: String) {
    BOKEH_DRIFT("Bokeh Drift"),
    FLUID_WAVES("Fluid Waves"),
    STARBURST_SPIN("Starburst Rays"),
    SYNTH_GRID("Synth Grid"),
    CALM_MATTE("Calm Matte")
}


enum class AppSkin(val label: String, val tagline: String) {
    DEFAULT("Sonora Classic", "Original Sonora look & individual custom mixes"),
    LIQUID_GLASS_POP("Liquid Glass Pop", "Iridescent frosted glass, aurora blur & jelly physics"),
    PHANTOM_KINETIC("Phantom Kinetic", "Stark black & crimson zine, skewed HUD & slash wipes"),
    TACTILE_HIFI("Tactile Hi-Fi", "Matte hardware deck, safety orange & dual tape reels"),
    Y2K_CHROME_AERO("Y2K Chrome & Aero", "Glossy 3D gel buttons, brushed silver & aqua bubbles"),
    SWISS_MONOGRAPH("Swiss Monograph", "Archival paper, 1dp gallery grid & serif liner notes")
}
