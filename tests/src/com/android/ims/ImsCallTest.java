/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.ims;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import android.telephony.ims.ImsCallProfile;
import android.telephony.ims.ImsCallSession;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.SmallTest;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@SmallTest
public class ImsCallTest extends ImsTestBase {

    private ImsCallProfile mTestCallProfile;

    @Before
    public void setUp() throws Exception {
        super.setUp();
        mTestCallProfile = new ImsCallProfile();
    }

    @Test
    public void testCallSessionUpdatedClearsPendingUpdate() throws Exception {
        ImsCall imsCall = new ImsCall(mContext, mTestCallProfile);
        ImsCallSession mockSession = mock(ImsCallSession.class);
        imsCall.attachSession(mockSession);

        ImsCall.ImsCallSessionListenerProxy listener = imsCall.getImsCallSessionListenerProxy();

        // 1. Initially, no update is pending
        assertFalse(imsCall.hasPendingUpdate());

        // 2. Receive update request notification from session
        listener.callSessionUpdateReceived(mockSession, mTestCallProfile);
        assertTrue(imsCall.hasPendingUpdate());

        // 3. When session update completes, callSessionUpdated should clear pending update state
        listener.callSessionUpdated(mockSession, mTestCallProfile);
        assertFalse(imsCall.hasPendingUpdate());
    }
}
