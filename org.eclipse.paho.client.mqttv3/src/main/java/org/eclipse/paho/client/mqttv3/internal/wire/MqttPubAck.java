/*******************************************************************************
 * Copyright (c) 2009, 2015 IBM Corp.
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * and Eclipse Distribution License v1.0 which accompany this distribution. 
 *
 * The Eclipse Public License is available at 
 *    https://www.eclipse.org/legal/epl-2.0
 * and the Eclipse Distribution License is available at 
 *   https://www.eclipse.org/org/documents/edl-v10.php
 *
 * Contributors:
 *    Dave Locke - initial API and implementation and/or initial documentation
 *    Ian Craggs - ack control (bug 472172)
 *    KIM - parse optional PUBACK trailing bytes (MQTT 5 reason/properties); never expose null payload on wire encode
 */
package org.eclipse.paho.client.mqttv3.internal.wire;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;

import org.eclipse.paho.client.mqttv3.MqttException;



/**
 * An on-the-wire representation of an MQTT PUBACK message.
 */
public class MqttPubAck extends MqttAck {
	
	/** Trailing bytes after message id (MQTT 5 reason code / properties). Never null. */
	private byte[] payload = new byte[0];

	@Override
	public byte[] getPayload() throws MqttException {
		return payload;
	}

	public MqttPubAck(byte info, byte[] data) throws IOException {
		super(MqttWireMessage.MESSAGE_TYPE_PUBACK);
		ByteArrayInputStream bais = new ByteArrayInputStream(data);
		DataInputStream dis = new DataInputStream(bais);
		msgId = dis.readUnsignedShort();
		readTrailingPayload(dis);
		dis.close();
	}
	
	public MqttPubAck(MqttPublish publish) {
		super(MqttWireMessage.MESSAGE_TYPE_PUBACK);
		msgId = publish.getMessageId();
	}
	
	public MqttPubAck(int messageId) {
		super(MqttWireMessage.MESSAGE_TYPE_PUBACK);
		msgId = messageId;
	}
	
	protected byte[] getVariableHeader() throws MqttException {
		return encodeMessageId();
	}

	/**
	 * Bytes after the 2-byte message id in the variable portion of PUBACK.
	 * Uses read-until-EOF instead of {@link DataInputStream#available()} so parsing
	 * stays correct if the backing stream implementation changes.
	 */
	private void readTrailingPayload(DataInputStream dis) throws IOException {
		ByteArrayOutputStream rest = new ByteArrayOutputStream();
		byte[] buf = new byte[256];
		int n;
		while ((n = dis.read(buf)) != -1) {
			rest.write(buf, 0, n);
		}
		if (rest.size() > 0) {
			payload = rest.toByteArray();
		}
	}
}
