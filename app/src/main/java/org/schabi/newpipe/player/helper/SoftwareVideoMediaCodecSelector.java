package org.schabi.newpipe.player.helper;

import android.media.MediaCodecList;
import android.os.Build;

import com.google.android.exoplayer2.mediacodec.MediaCodecInfo;
import com.google.android.exoplayer2.mediacodec.MediaCodecSelector;
import com.google.android.exoplayer2.mediacodec.MediaCodecUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Restricts video decoder discovery to codecs Android identifies as software codecs.
 * Audio decoder selection is left unchanged.
 */
public final class SoftwareVideoMediaCodecSelector implements MediaCodecSelector {
    private final MediaCodecSelector delegate;

    public SoftwareVideoMediaCodecSelector(final MediaCodecSelector delegate) {
        this.delegate = delegate;
    }

    @Override
    public List<MediaCodecInfo> getDecoderInfos(final String mimeType,
                                                final boolean requiresSecureDecoder,
                                                final boolean requiresTunnelingDecoder)
            throws MediaCodecUtil.DecoderQueryException {
        final List<MediaCodecInfo> decoders = delegate.getDecoderInfos(
                mimeType, requiresSecureDecoder, requiresTunnelingDecoder);
        if (!mimeType.startsWith("video/")) {
            return decoders;
        }

        final List<MediaCodecInfo> softwareDecoders = new ArrayList<>();
        for (final MediaCodecInfo decoder : decoders) {
            if (isSoftwareCodec(decoder.name)) {
                softwareDecoders.add(decoder);
            }
        }
        return Collections.unmodifiableList(softwareDecoders);
    }

    @Override
    public MediaCodecInfo getPassthroughDecoderInfo()
            throws MediaCodecUtil.DecoderQueryException {
        return delegate.getPassthroughDecoderInfo();
    }

    private static boolean isSoftwareCodec(final String codecName) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            for (final android.media.MediaCodecInfo codec
                    : new MediaCodecList(MediaCodecList.ALL_CODECS).getCodecInfos()) {
                if (codecName.equals(codec.getName())) {
                    return codec.isSoftwareOnly();
                }
            }
            return false;
        }

        // Android versions before API 29 do not expose isSoftwareOnly().
        final String lowerName = codecName.toLowerCase(java.util.Locale.ROOT);
        return lowerName.startsWith("omx.google.")
                || lowerName.startsWith("c2.android.")
                || lowerName.startsWith("c2.google.");
    }
}
