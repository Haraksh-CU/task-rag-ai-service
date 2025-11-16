package com.example.rag.type;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.usertype.UserType;

import java.io.Serializable;
import java.sql.*;
import java.util.Arrays;

public class VectorType implements UserType<float[]> {

    @Override
    public int getSqlType() {
        return Types.OTHER;
    }

    @Override
    public Class<float[]> returnedClass() {
        return float[].class;
    }

    @Override
    public float[] nullSafeGet(ResultSet rs, int pos, SharedSessionContractImplementor session, Object owner) throws SQLException {
        String s = rs.getString(pos);
        if (s == null || s.isEmpty()) return null;
        s = s.substring(1, s.length() - 1);
        String[] parts = s.split(",");
        float[] vec = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            vec[i] = Float.parseFloat(parts[i].trim());
        }
        return vec;
    }

    @Override
    public void nullSafeSet(PreparedStatement st, float[] value, int index, SharedSessionContractImplementor session) throws SQLException {
        if (value == null) {
            st.setNull(index, Types.OTHER);
            return;
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < value.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(value[i]);
        }
        sb.append("]");
        st.setObject(index, sb.toString(), Types.OTHER);
    }

    @Override public boolean equals(float[] x, float[] y) { return Arrays.equals(x, y); }
    @Override public int hashCode(float[] x) { return Arrays.hashCode(x); }
    @Override public float[] deepCopy(float[] v) { return v == null ? null : Arrays.copyOf(v, v.length); }
    @Override public boolean isMutable() { return true; }
    @Override public Serializable disassemble(float[] v) { return deepCopy(v); }
    @Override public float[] assemble(Serializable c, Object o) { return deepCopy((float[]) c); }
}