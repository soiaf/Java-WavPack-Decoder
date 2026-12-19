/*
** WordsUtils.java
**
** Copyright (c) 2007 - 2026 Peter McQuillan
**
** All Rights Reserved.
**                       
** Distributed under the BSD Software License (see license.txt)  
**
*/

package com.beatofthedrum.wvdecoder;

class WordsUtils
{



    //////////////////////////////// local macros /////////////////////////////////

    static final int LIMIT_ONES = 16; // maximum consecutive 1s sent for "div" data

    // these control the time constant "slow_level" which is used for hybrid mode
    // that controls bitrate as a function of residual level (HYBRID_BITRATE).
    static final int SLS = 8;
    static final int SLO = ((1 << (SLS - 1)));


    // these control the time constant of the 3 median level breakpoints
    static final int DIV0 = 128; // 5/7 of samples
    static final int DIV1 = 64;  // 10/49 of samples
    static final int DIV2 = 32;  // 20/343 of samples


    ///////////////////////////// local table storage ////////////////////////////

    static final char nbits_table [] = 
    {
    0, 1, 2, 2, 3, 3, 3, 3, 4, 4, 4, 4, 4, 4, 4, 4,     // 0 - 15
    5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5,     // 16 - 31
    6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6,     // 32 - 47
    6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6,     // 48 - 63
    7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7,     // 64 - 79
    7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7,     // 80 - 95
    7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7,     // 96 - 111
    7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7,     // 112 - 127
    8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8,     // 128 - 143
    8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8,     // 144 - 159
    8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8,     // 160 - 175
    8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8,     // 176 - 191
    8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8,     // 192 - 207
    8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8,     // 208 - 223
    8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8,     // 224 - 239
    8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8      // 240 - 255
    };


    static final int log2_table [] = 
    {
    0x00, 0x01, 0x03, 0x04, 0x06, 0x07, 0x09, 0x0a, 0x0b, 0x0d, 0x0e, 0x10, 0x11, 0x12, 0x14, 0x15,
    0x16, 0x18, 0x19, 0x1a, 0x1c, 0x1d, 0x1e, 0x20, 0x21, 0x22, 0x24, 0x25, 0x26, 0x28, 0x29, 0x2a,
    0x2c, 0x2d, 0x2e, 0x2f, 0x31, 0x32, 0x33, 0x34, 0x36, 0x37, 0x38, 0x39, 0x3b, 0x3c, 0x3d, 0x3e,
    0x3f, 0x41, 0x42, 0x43, 0x44, 0x45, 0x47, 0x48, 0x49, 0x4a, 0x4b, 0x4d, 0x4e, 0x4f, 0x50, 0x51,
    0x52, 0x54, 0x55, 0x56, 0x57, 0x58, 0x59, 0x5a, 0x5c, 0x5d, 0x5e, 0x5f, 0x60, 0x61, 0x62, 0x63,
    0x64, 0x66, 0x67, 0x68, 0x69, 0x6a, 0x6b, 0x6c, 0x6d, 0x6e, 0x6f, 0x70, 0x71, 0x72, 0x74, 0x75,
    0x76, 0x77, 0x78, 0x79, 0x7a, 0x7b, 0x7c, 0x7d, 0x7e, 0x7f, 0x80, 0x81, 0x82, 0x83, 0x84, 0x85,
    0x86, 0x87, 0x88, 0x89, 0x8a, 0x8b, 0x8c, 0x8d, 0x8e, 0x8f, 0x90, 0x91, 0x92, 0x93, 0x94, 0x95,
    0x96, 0x97, 0x98, 0x99, 0x9a, 0x9b, 0x9b, 0x9c, 0x9d, 0x9e, 0x9f, 0xa0, 0xa1, 0xa2, 0xa3, 0xa4,
    0xa5, 0xa6, 0xa7, 0xa8, 0xa9, 0xa9, 0xaa, 0xab, 0xac, 0xad, 0xae, 0xaf, 0xb0, 0xb1, 0xb2, 0xb2,
    0xb3, 0xb4, 0xb5, 0xb6, 0xb7, 0xb8, 0xb9, 0xb9, 0xba, 0xbb, 0xbc, 0xbd, 0xbe, 0xbf, 0xc0, 0xc0,
    0xc1, 0xc2, 0xc3, 0xc4, 0xc5, 0xc6, 0xc6, 0xc7, 0xc8, 0xc9, 0xca, 0xcb, 0xcb, 0xcc, 0xcd, 0xce,
    0xcf, 0xd0, 0xd0, 0xd1, 0xd2, 0xd3, 0xd4, 0xd4, 0xd5, 0xd6, 0xd7, 0xd8, 0xd8, 0xd9, 0xda, 0xdb,
    0xdc, 0xdc, 0xdd, 0xde, 0xdf, 0xe0, 0xe0, 0xe1, 0xe2, 0xe3, 0xe4, 0xe4, 0xe5, 0xe6, 0xe7, 0xe7,
    0xe8, 0xe9, 0xea, 0xea, 0xeb, 0xec, 0xed, 0xee, 0xee, 0xef, 0xf0, 0xf1, 0xf1, 0xf2, 0xf3, 0xf4,
    0xf4, 0xf5, 0xf6, 0xf7, 0xf7, 0xf8, 0xf9, 0xf9, 0xfa, 0xfb, 0xfc, 0xfc, 0xfd, 0xfe, 0xff, 0xff
    };



    static final int exp2_table [] = 
    {
    0x00, 0x01, 0x01, 0x02, 0x03, 0x03, 0x04, 0x05, 0x06, 0x06, 0x07, 0x08, 0x08, 0x09, 0x0a, 0x0b,
    0x0b, 0x0c, 0x0d, 0x0e, 0x0e, 0x0f, 0x10, 0x10, 0x11, 0x12, 0x13, 0x13, 0x14, 0x15, 0x16, 0x16,
    0x17, 0x18, 0x19, 0x19, 0x1a, 0x1b, 0x1c, 0x1d, 0x1d, 0x1e, 0x1f, 0x20, 0x20, 0x21, 0x22, 0x23,
    0x24, 0x24, 0x25, 0x26, 0x27, 0x28, 0x28, 0x29, 0x2a, 0x2b, 0x2c, 0x2c, 0x2d, 0x2e, 0x2f, 0x30,
    0x30, 0x31, 0x32, 0x33, 0x34, 0x35, 0x35, 0x36, 0x37, 0x38, 0x39, 0x3a, 0x3a, 0x3b, 0x3c, 0x3d,
    0x3e, 0x3f, 0x40, 0x41, 0x41, 0x42, 0x43, 0x44, 0x45, 0x46, 0x47, 0x48, 0x48, 0x49, 0x4a, 0x4b,
    0x4c, 0x4d, 0x4e, 0x4f, 0x50, 0x51, 0x51, 0x52, 0x53, 0x54, 0x55, 0x56, 0x57, 0x58, 0x59, 0x5a,
    0x5b, 0x5c, 0x5d, 0x5e, 0x5e, 0x5f, 0x60, 0x61, 0x62, 0x63, 0x64, 0x65, 0x66, 0x67, 0x68, 0x69,
    0x6a, 0x6b, 0x6c, 0x6d, 0x6e, 0x6f, 0x70, 0x71, 0x72, 0x73, 0x74, 0x75, 0x76, 0x77, 0x78, 0x79,
    0x7a, 0x7b, 0x7c, 0x7d, 0x7e, 0x7f, 0x80, 0x81, 0x82, 0x83, 0x84, 0x85, 0x87, 0x88, 0x89, 0x8a,
    0x8b, 0x8c, 0x8d, 0x8e, 0x8f, 0x90, 0x91, 0x92, 0x93, 0x95, 0x96, 0x97, 0x98, 0x99, 0x9a, 0x9b,
    0x9c, 0x9d, 0x9f, 0xa0, 0xa1, 0xa2, 0xa3, 0xa4, 0xa5, 0xa6, 0xa8, 0xa9, 0xaa, 0xab, 0xac, 0xad,
    0xaf, 0xb0, 0xb1, 0xb2, 0xb3, 0xb4, 0xb6, 0xb7, 0xb8, 0xb9, 0xba, 0xbc, 0xbd, 0xbe, 0xbf, 0xc0,
    0xc2, 0xc3, 0xc4, 0xc5, 0xc6, 0xc8, 0xc9, 0xca, 0xcb, 0xcd, 0xce, 0xcf, 0xd0, 0xd2, 0xd3, 0xd4,
    0xd6, 0xd7, 0xd8, 0xd9, 0xdb, 0xdc, 0xdd, 0xde, 0xe0, 0xe1, 0xe2, 0xe4, 0xe5, 0xe6, 0xe8, 0xe9,
    0xea, 0xec, 0xed, 0xee, 0xf0, 0xf1, 0xf2, 0xf4, 0xf5, 0xf6, 0xf8, 0xf9, 0xfa, 0xfc, 0xfd, 0xff
    };


    static final char ones_count_table [] = 
    {
    0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,4,0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,5,
    0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,4,0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,6,
    0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,4,0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,5,
    0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,4,0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,7,
    0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,4,0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,5,
    0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,4,0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,6,
    0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,4,0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,5,
    0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,4,0,1,0,2,0,1,0,3,0,1,0,2,0,1,0,8
    };



    ///////////////////////////// executable code ////////////////////////////////


    // Read the median log2 values from the specifed metadata structure, convert
    // them back to 32-bit unsigned values and store them. If length is not
    // exactly correct then we flag and return an error.

    static int read_entropy_vars(WavpackStream wps, WavpackMetadata wpmd)
    {
        byte byteptr [] = wpmd.data; //byteptr needs to be unsigned chars, so convert to int array
        int [] b_array = new int[12];
        int i = 0;
        words_data w = new words_data();

        for (i = 0; i < 6; i++)
        {
            b_array[i] = (byteptr[i] & 0xff);
        }

        w.holding_one = 0;
        w.holding_zero = 0;

        if (wpmd.byte_length != 12)
        {
            if ((wps.wphdr.flags & (Defines.MONO_FLAG | Defines.FALSE_STEREO)) == 0)
            {
                return Defines.FALSE;
            }
        }

        w.c[0].median[0] = exp2s(b_array[0] + (b_array[1] << 8));
        w.c[0].median[1] = exp2s(b_array[2] + (b_array[3] << 8));
        w.c[0].median[2] = exp2s(b_array[4] + (b_array[5] << 8));

        if ((wps.wphdr.flags & (Defines.MONO_FLAG | Defines.FALSE_STEREO)) == 0)
        {
            for (i = 6; i < 12; i++)
            {
                b_array[i] = (byteptr[i] & 0xff);
            }
            w.c[1].median[0] = exp2s(b_array[6] + (b_array[7] << 8));
            w.c[1].median[1] = exp2s(b_array[8] + (b_array[9] << 8));
            w.c[1].median[2] = exp2s(b_array[10] + (b_array[11] << 8));
        }

        wps.w = w;

        return Defines.TRUE;
    }


    // Read the hybrid related values from the specifed metadata structure, convert
    // them back to their internal formats and store them. The extended profile
    // stuff is not implemented yet, so return an error if we get more data than
    // we know what to do with.

    static int read_hybrid_profile(WavpackStream wps, WavpackMetadata wpmd)
    {
        byte byteptr [] = wpmd.data;
        int bytecnt = wpmd.byte_length;
        int buffer_counter = 0;
        int uns_buf = 0;
        int uns_buf_plusone = 0;

        if ((wps.wphdr.flags & Defines.HYBRID_BITRATE) != 0)
        {
            uns_buf = (byteptr[buffer_counter] & 0xff);
            uns_buf_plusone = (byteptr[buffer_counter + 1] & 0xff);

            wps.w.c[0].slow_level = exp2s(uns_buf + (uns_buf_plusone << 8));
            buffer_counter = buffer_counter + 2;

            if ((wps.wphdr.flags & (Defines.MONO_FLAG | Defines.FALSE_STEREO)) == 0)
            {
                uns_buf = (byteptr[buffer_counter] & 0xff);
                uns_buf_plusone = (byteptr[buffer_counter + 1] & 0xff);
                wps.w.c[1].slow_level = exp2s(uns_buf + (uns_buf_plusone << 8));
                buffer_counter = buffer_counter + 2;
            }
        }

        uns_buf = (byteptr[buffer_counter] & 0xff);
        uns_buf_plusone = (byteptr[buffer_counter + 1] & 0xff);

        wps.w.bitrate_acc[0] = (uns_buf + (uns_buf_plusone << 8)) << 16;
        buffer_counter = buffer_counter + 2;

        if ((wps.wphdr.flags & (Defines.MONO_FLAG | Defines.FALSE_STEREO)) == 0)
        {
            uns_buf = (byteptr[buffer_counter] & 0xff);
            uns_buf_plusone = (byteptr[buffer_counter + 1] & 0xff);

            wps.w.bitrate_acc[1] = (uns_buf + (uns_buf_plusone << 8)) << 16;
            buffer_counter = buffer_counter + 2;
        }

        if (buffer_counter < bytecnt)
        {
            uns_buf = (byteptr[buffer_counter] & 0xff);
            uns_buf_plusone = (byteptr[buffer_counter + 1] & 0xff);

            wps.w.bitrate_delta[0] = exp2s((uns_buf + (uns_buf_plusone << 8)));
            buffer_counter = buffer_counter + 2;

            if ((wps.wphdr.flags & (Defines.MONO_FLAG | Defines.FALSE_STEREO)) == 0)
            {
                uns_buf = (byteptr[buffer_counter] & 0xff);
                uns_buf_plusone = (byteptr[buffer_counter + 1] & 0xff);
                wps.w.bitrate_delta[1] = exp2s((uns_buf + (uns_buf_plusone << 8)));
                buffer_counter = buffer_counter + 2;
            }

            if (buffer_counter < bytecnt)
                return Defines.FALSE;
        }
        else
            wps.w.bitrate_delta[0] = wps.w.bitrate_delta[1] = 0;

        return Defines.TRUE;
    }

    // This function is called during both encoding and decoding of hybrid data to
    // update the "error_limit" variable which determines the maximum sample error
    // allowed in the main bitstream. In the HYBRID_BITRATE mode (which is the only
    // currently implemented) this is calculated from the slow_level values and the
    // bitrate accumulators. Note that the bitrate accumulators can be changing.

    static words_data update_error_limit(words_data w, long flags)
    {
        int bitrate_0 = (int) ((w.bitrate_acc[0] += w.bitrate_delta[0]) >> 16);

        if ((flags & (Defines.MONO_FLAG | Defines.FALSE_STEREO)) != 0)
        {
            if ((flags & Defines.HYBRID_BITRATE) != 0)
            {
                int slow_log_0 = (int) ((w.c[0].slow_level + SLO) >> SLS);

                if (slow_log_0 - bitrate_0 > -0x100)
                    w.c[0].error_limit = exp2s(slow_log_0 - bitrate_0 + 0x100);
                else
                    w.c[0].error_limit = 0;
            }
            else
                w.c[0].error_limit = exp2s(bitrate_0);
        }
        else
        {
            int bitrate_1 = (int) ((w.bitrate_acc[1] += w.bitrate_delta[1]) >> 16);

            if ((flags & Defines.HYBRID_BITRATE) != 0)
            {
                int slow_log_0 = (int) ((w.c[0].slow_level + SLO) >> SLS);
                int slow_log_1 = (int) ((w.c[1].slow_level + SLO) >> SLS);

                if ((flags & Defines.HYBRID_BALANCE) != 0)
                {
                    int balance = (slow_log_1 - slow_log_0 + bitrate_1 + 1) >> 1;

                    if (balance > bitrate_0)
                    {
                        bitrate_1 = bitrate_0 * 2;
                        bitrate_0 = 0;
                    }
                    else if (-balance > bitrate_0)
                    {
                        bitrate_0 = bitrate_0 * 2;
                        bitrate_1 = 0;
                    }
                    else
                    {
                        bitrate_1 = bitrate_0 + balance;
                        bitrate_0 = bitrate_0 - balance;
                    }
                }

                if (slow_log_0 - bitrate_0 > -0x100)
                    w.c[0].error_limit = exp2s(slow_log_0 - bitrate_0 + 0x100);
                else
                    w.c[0].error_limit = 0;

                if (slow_log_1 - bitrate_1 > -0x100)
                    w.c[1].error_limit = exp2s(slow_log_1 - bitrate_1 + 0x100);
                else
                    w.c[1].error_limit = 0;
            }
            else
            {
                w.c[0].error_limit = exp2s(bitrate_0);
                w.c[1].error_limit = exp2s(bitrate_1);
            }
        }

        return w;
    }


    // Read the next word from the bitstream "wvbits" and return the value. This
    // function can be used for hybrid or lossless streams

    static int get_words(long nsamples, long flags, words_data w, Bitstream bs, int [] buffer, int bufferStartPos)
    {
        if ((flags & (Defines.HYBRID_FLAG | Defines.HYBRID_BITRATE)) == 0 && w.c[0].error_limit == 0 && w.c[1].error_limit == 0)
            return get_words_lossless(nsamples, flags, w, bs, buffer, bufferStartPos);
        return get_words_general(nsamples, flags, w, bs, buffer, bufferStartPos);
    }

    /** Next byte of the bitstream (refilling from the file when needed). */
    private static int nextByte(Bitstream bs)
    {
        bs.ptr++;
        bs.buf_index++;
        if (bs.ptr == bs.end)
            BitsUtils.bs_read(bs);
        return bs.buf[bs.buf_index] & 0xff;
    }

    // Lossless (non-hybrid) version of get_words. This is a sped-up version of the general (old)
	// version of get_words_general. 
	// The main changes are
	// - removed the hybrid branches (error_limit, HYBRID_BITRATE, the slow-level bitrate code)
	// - changed the logs to ints, using >>> where an unsigned shift is needed
	// - turned the median divisions into shifts
	// - inlined getbit, getbits, read_code and count_bits, with the bit reader and medians in local variables.
	
    static int get_words_lossless(long nsamples, long flags, words_data w, Bitstream bs, int [] buffer, int bufferStartPos)
    {
        final boolean mono = (flags & (Defines.MONO_FLAG | Defines.FALSE_STEREO)) != 0;
        final int total = (int) (mono ? nsamples : nsamples * 2);
        entropy_data e0 = w.c[0], e1 = w.c[1];
        // current channel (m*) and other channel (o*); stereo starts on channel 0
        int m0 = (int) e0.median[0], m1 = (int) e0.median[1], m2 = (int) e0.median[2];
        int o0 = (int) e1.median[0], o1 = (int) e1.median[1], o2 = (int) e1.median[2];
        boolean cur1 = false;                      // is the current channel 1?
        int zeros_acc = (int) w.zeros_acc;
        int holding_one = (int) w.holding_one;
        int holding_zero = w.holding_zero;
        int sr = (int) bs.sr;
        int bc = bs.bc;
        // the bitstream position in locals (a call per byte is costly without a JIT)
        final byte[] buf = bs.buf;
        int ptr = bs.ptr, bi = bs.buf_index, end = bs.end;
        int out = bufferStartPos;
        int csamples;

        for (csamples = 0; csamples < total; ++csamples)
        {
            if (!mono && csamples > 0)
            {
                int t;
                t = m0; m0 = o0; o0 = t;
                t = m1; m1 = o1; o1 = t;
                t = m2; m2 = o2; o2 = t;
                cur1 = !cur1;
            }

            int ones_count;

            if ((m0 & ~1) == 0 && holding_zero == 0 && holding_one == 0 && (o0 & ~1) == 0)
            {
                if (zeros_acc != 0)
                {
                    --zeros_acc;
                    if (zeros_acc != 0)
                    {
                        entropy_data e = cur1 ? e1 : e0;
                        e.slow_level -= (e.slow_level + SLO) >> SLS;
                        buffer[out++] = 0;
                        continue;
                    }
                }
                else
                {
                    int cbits = 0, bit;
                    if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; sr = buf[bi] & 0xff; bc = 7; }
                    bit = sr & 1; sr >>>= 1;
                    while (cbits < 33 && bit != 0)
                    {
                        cbits++;
                        if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; sr = buf[bi] & 0xff; bc = 7; }
                        bit = sr & 1; sr >>>= 1;
                    }
                    if (cbits == 33)
                        break;
                    if (cbits < 2)
                        zeros_acc = cbits;
                    else
                    {
                        int mask;
                        --cbits;
                        for (mask = 1, zeros_acc = 0; cbits > 0; mask <<= 1)
                        {
                            if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; sr = buf[bi] & 0xff; bc = 7; }
                            if ((sr & 1) != 0) zeros_acc |= mask;
                            sr >>>= 1;
                            cbits--;
                        }
                        zeros_acc |= mask;
                    }
                    if (zeros_acc != 0)
                    {
                        entropy_data e = cur1 ? e1 : e0;
                        e.slow_level -= (e.slow_level + SLO) >> SLS;
                        m0 = m1 = m2 = o0 = o1 = o2 = 0;
                        buffer[out++] = 0;
                        continue;
                    }
                }
            }

            if (holding_zero != 0)
            {
                ones_count = holding_zero = 0;
            }
            else
            {
                int next8;
                if (bc < 8)
                {
                    { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; sr |= (buf[bi] & 0xff) << bc; }
                    next8 = sr & 0xff;
                    bc += 8;
                }
                else
                    next8 = sr & 0xff;

                if (next8 == 0xff)
                {
                    int bit;
                    bc -= 8;
                    sr >>>= 8;
                    ones_count = 8;
                    if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; sr = buf[bi] & 0xff; bc = 7; }
                    bit = sr & 1; sr >>>= 1;
                    while (ones_count < (LIMIT_ONES + 1) && bit != 0)
                    {
                        ones_count++;
                        if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; sr = buf[bi] & 0xff; bc = 7; }
                        bit = sr & 1; sr >>>= 1;
                    }
                    if (ones_count == (LIMIT_ONES + 1))
                        break;
                    if (ones_count == LIMIT_ONES)
                    {
                        int cbits = 0;
                        if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; sr = buf[bi] & 0xff; bc = 7; }
                        bit = sr & 1; sr >>>= 1;
                        while (cbits < 33 && bit != 0)
                        {
                            cbits++;
                            if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; sr = buf[bi] & 0xff; bc = 7; }
                            bit = sr & 1; sr >>>= 1;
                        }
                        if (cbits == 33)
                            break;
                        if (cbits < 2)
                            ones_count = cbits;
                        else
                        {
                            int mask;
                            for (mask = 1, ones_count = 0; --cbits > 0; mask <<= 1)
                            {
                                if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; sr = buf[bi] & 0xff; bc = 7; }
                                if ((sr & 1) != 0) ones_count |= mask;
                                sr >>>= 1;
                            }
                            ones_count |= mask;
                        }
                        ones_count += LIMIT_ONES;
                    }
                }
                else
                {
                    ones_count = ones_count_table[next8];
                    bc -= ones_count + 1;
                    sr >>>= ones_count + 1;
                }

                if (holding_one != 0)
                {
                    holding_one = ones_count & 1;
                    ones_count = (ones_count >>> 1) + 1;
                }
                else
                {
                    holding_one = ones_count & 1;
                    ones_count >>>= 1;
                }
                holding_zero = ~holding_one & 1;
            }

            int low, high;
            if (ones_count == 0)
            {
                low = 0;
                high = (m0 >>> 4);
                m0 -= ((m0 + (DIV0 - 2)) >>> 7) << 1;
            }
            else
            {
                low = (m0 >>> 4) + 1;
                m0 += ((m0 + DIV0) >>> 7) * 5;
                if (ones_count == 1)
                {
                    high = low + (m1 >>> 4);
                    m1 -= ((m1 + (DIV1 - 2)) >>> 6) << 1;
                }
                else
                {
                    low += (m1 >>> 4) + 1;
                    m1 += ((m1 + DIV1) >>> 6) * 5;
                    if (ones_count == 2)
                    {
                        high = low + (m2 >>> 4);
                        m2 -= ((m2 + (DIV2 - 2)) >>> 5) << 1;
                    }
                    else
                    {
                        low += (ones_count - 2) * ((m2 >>> 4) + 1);
                        high = low + (m2 >>> 4);
                        m2 += ((m2 + DIV2) >>> 5) * 5;
                    }
                }
            }

            // read_code(high - low), inlined
            int maxcode = high - low, mid;
            int bitcount;
            if ((maxcode >>> 8) == 0) bitcount = nbits_table[maxcode];
            else if ((maxcode >>> 16) == 0) bitcount = nbits_table[maxcode >>> 8] + 8;
            else if ((maxcode >>> 24) == 0) bitcount = nbits_table[maxcode >>> 16] + 16;
            else bitcount = nbits_table[maxcode >>> 24] + 24;

            if (bitcount == 0)
                mid = 0;
            else
            {
                int extras = (bitcount == 32 ? 0 : (1 << bitcount)) - maxcode - 1;
                int nb = bitcount - 1, code;
                // getbits(nb)
                while (nb > bc)
                {
                    { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; sr |= (buf[bi] & 0xff) << bc; }
                    bc += 8;
                }
                code = sr;
                if (bc > 32)
                {
                    bc -= nb;
                    sr = (buf[bi] & 0xff) >> (8 - bc);   // the byte just read (position is in locals)
                }
                else
                {
                    bc -= nb;
                    sr >>>= nb;                    // nb <= 31
                }
                code &= (1 << nb) - 1;
                if (code >= extras)
                {
                    code = (code << 1) - extras;
                    if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; sr = buf[bi] & 0xff; bc = 7; }
                    if ((sr & 1) != 0) ++code;
                    sr >>>= 1;
                }
                mid = code;
            }
            mid += low;

            // sign
            if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; sr = buf[bi] & 0xff; bc = 7; }
            buffer[out++] = ((sr & 1) != 0) ? ~mid : mid;
            sr >>>= 1;
        }

        // store the state back (the current channel's medians are m*)
        entropy_data cm = cur1 ? e1 : e0, om = cur1 ? e0 : e1;   // mono: cur1 stays false
        cm.median[0] = m0 & 0xffffffffL; cm.median[1] = m1 & 0xffffffffL; cm.median[2] = m2 & 0xffffffffL;
        om.median[0] = o0 & 0xffffffffL; om.median[1] = o1 & 0xffffffffL; om.median[2] = o2 & 0xffffffffL;
        w.zeros_acc = zeros_acc & 0xffffffffL;
        w.holding_one = holding_one;
        w.holding_zero = holding_zero;
        bs.sr = sr & 0xffffffffL;
        bs.bc = bc;
        bs.ptr = ptr;
        bs.buf_index = bi;

        return mono ? csamples : csamples / 2;
    }

    // The original get_words used for hybrid streams 
    // The general get_words (used for hybrid/lossy streams), rewritten for players without
    // a JIT (e.g. PS5, Xbox): the bit reader, medians and run state are kept in local
    // variables and getbit/getbits/read_code are inlined. Every expression is the same as
    // in the original (same long arithmetic), so the output is bit-identical.
    static int get_words_general(long nsamples, long flags, words_data w, Bitstream bs, int [] buffer, int bufferStartPos)
    {
        entropy_data [] c = w.c;
        final boolean mono = (flags & (Defines.MONO_FLAG | Defines.FALSE_STEREO)) != 0;
        final boolean hybrid = (flags & Defines.HYBRID_FLAG) > 0;
        final boolean hybrid_bitrate = (flags & Defines.HYBRID_BITRATE) > 0;
        final boolean hybrid_balance = (flags & Defines.HYBRID_BALANCE) != 0;
        long acc0 = w.bitrate_acc[0], acc1 = w.bitrate_acc[1];
        final long d0 = w.bitrate_delta[0], d1 = w.bitrate_delta[1];
        int csamples;
        int out = bufferStartPos;

        if (!mono)
            nsamples *= 2;

        // medians of the current channel (m*) and the other one (o*); the first sample is channel 0
        entropy_data e0 = c[0], e1 = c[1];
        long m0 = e0.median[0], m1 = e0.median[1], m2 = e0.median[2];
        long o0 = e1.median[0], o1 = e1.median[1], o2 = e1.median[2];
        boolean cur1 = false;
        long zeros_acc = w.zeros_acc, holding_one = w.holding_one;
        int holding_zero = w.holding_zero;

        // bit reader
        long sr = bs.sr;
        int bc = bs.bc, bitval = bs.bitval;
        final byte[] buf = bs.buf;
        int ptr = bs.ptr, bi = bs.buf_index, end = bs.end;

        for (csamples = 0; csamples < nsamples; ++csamples)
        {
            long ones_count, low, mid, high;

            if (!mono && csamples > 0)
            {
                long t;
                t = m0; m0 = o0; o0 = t;
                t = m1; m1 = o1; o1 = t;
                t = m2; m2 = o2; o2 = t;
                cur1 = !cur1;
            }
            entropy_data e = cur1 ? e1 : e0;

            if ((m0 & ~1) == 0 && holding_zero == 0 && holding_one == 0 && (o0 & ~1) == 0)
            {
                long mask;
                int cbits;

                if (zeros_acc > 0)
                {
                    --zeros_acc;

                    if (zeros_acc > 0)
                    {
                        e.slow_level -= (e.slow_level + SLO) >> SLS;
                        buffer[out++] = 0;
                        continue;
                    }
                }
                else
                {
                    cbits = 0;
                    if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; bc = 7; sr = (buf[bi] & 0xff); } bitval = (int) (sr & 1); sr = sr >> 1;

                    while (cbits < 33 && bitval > 0)
                    {
                        cbits++;
                        if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; bc = 7; sr = (buf[bi] & 0xff); } bitval = (int) (sr & 1); sr = sr >> 1;
                    }

                    if (cbits == 33)
                        break;

                    if (cbits < 2)
                        zeros_acc = cbits;
                    else
                    {
                        --cbits;

                        for (mask = 1, zeros_acc = 0; cbits > 0; mask <<= 1)
                        {
                            if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; bc = 7; sr = (buf[bi] & 0xff); } bitval = (int) (sr & 1); sr = sr >> 1;
                            if (bitval > 0)
                                zeros_acc |= mask;
                            cbits--;
                        }

                        zeros_acc |= mask;
                    }

                    if (zeros_acc > 0)
                    {
                        e.slow_level -= (e.slow_level + SLO) >> SLS;
                        m0 = m1 = m2 = o0 = o1 = o2 = 0;
                        buffer[out++] = 0;
                        continue;
                    }
                }
            }

            if (holding_zero > 0)
                ones_count = holding_zero = 0;
            else
            {
                int next8;

                if (bc < 8)
                {
                    if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++;
                    int uns_buf = (buf[bi] & 0xff);
                    sr = sr | (uns_buf << bc);
                    next8 = (int) (sr & 0xff);
                    bc += 8;
                }
                else
                    next8 = (int) (sr & 0xff);

                if (next8 == 0xff)
                {
                    bc -= 8;
                    sr >>= 8;

                    ones_count = 8;
                    if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; bc = 7; sr = (buf[bi] & 0xff); } bitval = (int) (sr & 1); sr = sr >> 1;

                    while (ones_count < (LIMIT_ONES + 1) && bitval > 0)
                    {
                        ones_count++;
                        if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; bc = 7; sr = (buf[bi] & 0xff); } bitval = (int) (sr & 1); sr = sr >> 1;
                    }

                    if (ones_count == (LIMIT_ONES + 1))
                        break;

                    if (ones_count == LIMIT_ONES)
                    {
                        long mask;
                        int cbits;

                        cbits = 0;
                        if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; bc = 7; sr = (buf[bi] & 0xff); } bitval = (int) (sr & 1); sr = sr >> 1;

                        while (cbits < 33 && bitval > 0)
                        {
                            cbits++;
                            if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; bc = 7; sr = (buf[bi] & 0xff); } bitval = (int) (sr & 1); sr = sr >> 1;
                        }

                        if (cbits == 33)
                            break;

                        if (cbits < 2)
                            ones_count = cbits;
                        else
                        {
                            for (mask = 1, ones_count = 0; --cbits > 0; mask <<= 1)
                            {
                                if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; bc = 7; sr = (buf[bi] & 0xff); } bitval = (int) (sr & 1); sr = sr >> 1;
                                if (bitval > 0)
                                    ones_count |= mask;
                            }
                            ones_count |= mask;
                        }

                        ones_count += LIMIT_ONES;
                    }
                }
                else
                {
                    bc -= (ones_count = ones_count_table[next8]) + 1;
                    sr = sr >> ones_count + 1;
                }

                if (holding_one > 0)
                {
                    holding_one = ones_count & 1;
                    ones_count = (ones_count >> 1) + 1;
                }
                else
                {
                    holding_one = ones_count & 1;
                    ones_count >>= 1;
                }

                holding_zero = (int) (~holding_one & 1);
            }

            if (hybrid && (mono || (csamples & 1) == 0))
            {
                // update_error_limit(w, flags), inlined; it uses the slow levels and bitrates of
                // channels 0 and 1 (not the medians)
                int bitrate_0 = (int) ((acc0 += d0) >> 16);

                if (mono)
                {
                    if (hybrid_bitrate)
                    {
                        int slow_log_0 = (int) ((e0.slow_level + SLO) >> SLS);

                        if (slow_log_0 - bitrate_0 > -0x100)
                            e0.error_limit = exp2s(slow_log_0 - bitrate_0 + 0x100);
                        else
                            e0.error_limit = 0;
                    }
                    else
                        e0.error_limit = exp2s(bitrate_0);
                }
                else
                {
                    int bitrate_1 = (int) ((acc1 += d1) >> 16);

                    if (hybrid_bitrate)
                    {
                        int slow_log_0 = (int) ((e0.slow_level + SLO) >> SLS);
                        int slow_log_1 = (int) ((e1.slow_level + SLO) >> SLS);

                        if (hybrid_balance)
                        {
                            int balance = (slow_log_1 - slow_log_0 + bitrate_1 + 1) >> 1;

                            if (balance > bitrate_0)
                            {
                                bitrate_1 = bitrate_0 * 2;
                                bitrate_0 = 0;
                            }
                            else if (-balance > bitrate_0)
                            {
                                bitrate_0 = bitrate_0 * 2;
                                bitrate_1 = 0;
                            }
                            else
                            {
                                bitrate_1 = bitrate_0 + balance;
                                bitrate_0 = bitrate_0 - balance;
                            }
                        }

                        if (slow_log_0 - bitrate_0 > -0x100)
                            e0.error_limit = exp2s(slow_log_0 - bitrate_0 + 0x100);
                        else
                            e0.error_limit = 0;

                        if (slow_log_1 - bitrate_1 > -0x100)
                            e1.error_limit = exp2s(slow_log_1 - bitrate_1 + 0x100);
                        else
                            e1.error_limit = 0;
                    }
                    else
                    {
                        e0.error_limit = exp2s(bitrate_0);
                        e1.error_limit = exp2s(bitrate_1);
                    }
                }
            }

            if (ones_count == 0)
            {
                low = 0;
                high = ((m0 >> 4) + 1) - 1;
                m0 -= (((m0 + (DIV0 - 2)) / DIV0) * 2);
            }
            else
            {
                low = ((m0 >> 4) + 1);
                m0 += ((m0 + DIV0) / DIV0) * 5;

                if (ones_count == 1)
                {
                    high = low + ((m1 >> 4) + 1) - 1;
                    m1 -= ((m1 + (DIV1 - 2)) / DIV1) * 2;
                }
                else
                {
                    low += ((m1 >> 4) + 1);
                    m1 += ((m1 + DIV1) / DIV1) * 5;

                    if (ones_count == 2)
                    {
                        high = low + ((m2 >> 4) + 1) - 1;
                        m2 -= ((m2 + (DIV2 - 2)) / DIV2) * 2;
                    }
                    else
                    {
                        low += (ones_count - 2) * ((m2 >> 4) + 1);
                        high = low + ((m2 >> 4) + 1) - 1;
                        m2 += ((m2 + DIV2) / DIV2) * 5;
                    }
                }
            }

            mid = (high + low + 1) >> 1;

            long error_limit = e.error_limit;
            if (error_limit == 0)
            {
                // mid = read_code(bs, high - low) + low, inlined
                long maxcode = high - low;
                int bitcount = count_bits(maxcode);
                long extras = (1L << bitcount) - maxcode - 1, code;

                if (bitcount == 0)
                    code = 0;
                else
                {
                    int nbits = bitcount - 1;
                    // code = getbits(nbits)
                    while (nbits > bc)
                    {
                        if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++;
                        int uns_buf = (buf[bi] & 0xff);
                        sr = sr | (uns_buf << bc);
                        sr = sr & 0xFFFFFFFFL;
                        bc += 8;
                    }
                    code = sr;
                    if (bc > 32)
                    {
                        bc -= nbits;
                        sr = (buf[bi] & 0xff) >> (8 - bc);
                    }
                    else
                    {
                        bc -= nbits;
                        sr >>= nbits;
                    }

                    code &= (1L << (bitcount - 1)) - 1;

                    if (code >= extras)
                    {
                        code = (code << 1) - extras;
                        if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; bc = 7; sr = (buf[bi] & 0xff); } bitval = (int) (sr & 1); sr = sr >> 1;
                        if (bitval > 0)
                            ++code;
                    }
                }

                mid = code + low;
            }
            else
                while (high - low > error_limit)
                {
                    if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; bc = 7; sr = (buf[bi] & 0xff); } bitval = (int) (sr & 1); sr = sr >> 1;

                    if (bitval > 0)
                        mid = (high + (low = mid) + 1) >> 1;
                    else
                        mid = ((high = mid - 1) + low + 1) >> 1;
                }

            if (bc > 0) bc--; else { if (++ptr == end) { bs.ptr = ptr; bs.buf_index = bi + 1; BitsUtils.bs_read(bs); ptr = 0; bi = 0; end = bs.end; } else bi++; bc = 7; sr = (buf[bi] & 0xff); } bitval = (int) (sr & 1); sr = sr >> 1;

            buffer[out++] = (bitval > 0) ? (int) ~mid : (int) mid;

            if (hybrid_bitrate)
            {
                // mylog2(mid), inlined
                long av = mid;
                int dbits, lg;

                if ((av += av >> 9) < (1 << 8))
                {
                    dbits = nbits_table[(int) av];
                    lg = (dbits << 8) + log2_table[(int) (av << (9 - dbits)) & 0xff];
                }
                else
                {
                    if (av < (1L << 16))
                        dbits = nbits_table[(int) (av >> 8)] + 8;
                    else if (av < (1L << 24))
                        dbits = nbits_table[(int) (av >> 16)] + 16;
                    else
                        dbits = nbits_table[(int) (av >> 24)] + 24;

                    lg = (dbits << 8) + log2_table[(int) (av >> (dbits - 9)) & 0xff];
                }

                e.slow_level = e.slow_level - ((e.slow_level + SLO) >> SLS) + lg;
            }
        }

        // store the state back (the current channel's medians are m*)
        entropy_data cm = cur1 ? e1 : e0, om = cur1 ? e0 : e1;
        cm.median[0] = m0; cm.median[1] = m1; cm.median[2] = m2;
        om.median[0] = o0; om.median[1] = o1; om.median[2] = o2;
        w.zeros_acc = zeros_acc;
        w.holding_one = holding_one;
        w.holding_zero = holding_zero;
        bs.sr = sr;
        bs.bc = bc;
        bs.bitval = bitval;
        bs.ptr = ptr;
        bs.buf_index = bi;
        w.bitrate_acc[0] = acc0;
        w.bitrate_acc[1] = acc1;

        return mono ? csamples : csamples / 2;
    }

    static int count_bits(long av)
    {
        if (av < (1 << 8))
        {
            return nbits_table[(int) av];
        }
        else
        {
            if (av < (1 << 16))
            {
                return nbits_table[(int) (av >>> 8)] + 8;
            }
            else
            {
                if (av < (1 << 24))
                {
                    return nbits_table[(int) (av >>> 16)] + 16;
                }
                else
                {
                    return nbits_table[(int) (av >>> 24)] + 24;
                }
            }
        }
    }


    // Read a single unsigned value from the specified bitstream with a value
    // from 0 to maxcode. If there are exactly a power of two number of possible
    // codes then this will read a fixed number of bits; otherwise it reads the
    // minimum number of bits and then determines whether another bit is needed
    // to define the code.

    static long read_code(Bitstream bs, long maxcode)
    {
        int bitcount = count_bits(maxcode);
        long extras = (1L << bitcount) - maxcode - 1, code;

        if (bitcount == 0)
        {
            return ((long) 0);
        }

        code = BitsUtils.getbits(bitcount - 1, bs);

        code &= (1L << (bitcount - 1)) - 1;

        if (code >= extras)
        {

            code = (code << 1) - extras;

            BitsUtils.getbit(bs);

            if (bs.bitval > 0)
                ++code;
        }

        return (code);
    }


    // The concept of a base 2 logarithm is used in many parts of WavPack. It is
    // a way of sufficiently accurately representing 32-bit signed and unsigned
    // values storing only 16 bits (actually fewer). It is also used in the hybrid
    // mode for quickly comparing the relative magnitude of large values (i.e.
    // division) and providing smooth exponentials using only addition.

    // These are not strict logarithms in that they become linear around zero and
    // can therefore represent both zero and negative values. They have 8 bits
    // of precision and in "roundtrip" conversions the total error never exceeds 1
    // part in 225 except for the cases of +/-115 and +/-195 (which error by 1).


    // This function returns the log2 for the specified 32-bit unsigned value.
    // The maximum value allowed is about 0xff800000 and returns 8447.

    static int mylog2(long avalue)
    {
        int dbits;

        if ((avalue += avalue >> 9) < (1 << 8))
        {
            dbits = nbits_table[(int) avalue];
            return (dbits << 8) + log2_table[(int) (avalue << (9 - dbits)) & 0xff];
        }
        else
        {
            if (avalue < (1L << 16))
                dbits = nbits_table[(int) (avalue >> 8)] + 8;

            else if (avalue < (1L << 24))
                dbits = nbits_table[(int) (avalue >> 16)] + 16;

            else
                dbits = nbits_table[(int) (avalue >> 24)] + 24;

            return (dbits << 8) + log2_table[(int) (avalue >> (dbits - 9)) & 0xff];
        }
    }


    // This function returns the log2 for the specified 32-bit signed value.
    // All input values are valid and the return values are in the range of
    // +/- 8192.

    int log2s(int value)
    {
        if (value < 0)
        {
            return -mylog2(-value);
        }
        else
        {
            return mylog2(value);
        }
    }


    // This function returns the original integer represented by the supplied
    // logarithm (at least within the provided accuracy). The log is signed,
    // but since a full 32-bit value is returned this can be used for unsigned
    // conversions as well (i.e. the input range is -8192 to +8447).

    static int exp2s(int log)
    {
        long value;

        if (log < 0)
            return -exp2s(-log);

        value = exp2_table[log & 0xff] | 0x100;

        if ((log >>= 8) <= 9)
            return ((int) (value >> (9 - log)));
        else
            return ((int) (value << (log - 9)));
    }


    // These two functions convert internal weights (which are normally +/-1024)
    // to and from an 8-bit signed character version for storage in metadata. The
    // weights are clipped here in the case that they are outside that range.

    static int restore_weight(byte weight)
    {
        int result;

        if ((result = (int) weight << 3) > 0)
            result += (result + 64) >> 7;

        return result;
    }

}
