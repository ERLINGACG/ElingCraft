package com.erling.efs.struct;

public class FileData {
    private byte[] data;

    private long size;

    public byte[] getData(long padding){
        if(padding > data.length){
            throw new IllegalArgumentException("padding must be less than data.length");
        }
        if(size == data.length){
            return data;
        }
        byte[] newData = new byte[(int)padding];
        System.arraycopy(data, 0, newData, 0, (int)size);
        return newData;
    }
    public byte[] getData() {
        return data;
    }
}
