FROM postgres:12.15-alpine3.18

# Set environment variables
ARG POSTGRES_DB

# Copy the dump file to the container
COPY ${POSTGRES_DB}.sql /docker-entrypoint-initdb.d/${POSTGRES_DB}.sql

# Expose the PostgreSQL port
EXPOSE 5432

# Run the PostgreSQL server
CMD ["postgres"]
